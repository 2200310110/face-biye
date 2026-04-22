package com.youlai.boot.moudle.syn.nsfz.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyClass;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyDept;
import com.youlai.boot.moudle.syn.nsfz.mapper.NsfzTreeMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzTree;
import com.youlai.boot.moudle.syn.nsfz.model.model.IdIssue1DTO;
import com.youlai.boot.moudle.syn.nsfz.model.model.NsfzTreeDto;
import com.youlai.boot.moudle.tree.model.response.TreeResponse;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NsfzTreeService extends ServiceImpl<NsfzTreeMapper, NsfzTree> {

    @Resource
    private NsfzTreeMapper nsfzTreeMapper;

    public List<TreeResponse> tree() {
        List<NsfzTree> treeList = baseMapper.selectList(new LambdaQueryWrapper<NsfzTree>());
        return treeUid(treeList);
    }

    /**
     * 比较两个TreeResponse节点的排序规则
     * 用于对children列表进行排序
     */
    private int compareTreeResponseNodes(TreeResponse node1, TreeResponse node2) {
        String name1 = node1.getName();
        String name2 = node2.getName();

        boolean containsBan1 = name1.contains("班");
        boolean containsBan2 = name2.contains("班");

        // 如果一个包含"班"，一个不包含"班"
        if (containsBan1 && !containsBan2) {
            return -1;
        }
        if (!containsBan1 && containsBan2) {
            return 1;
        }

        // 如果都包含"班"或都不包含"班"，则按名称中的数字排序
        return compareByNameNumber(name1, name2);
    }


    /**
     * 按名称中的数字进行比较
     */
    private int compareByNameNumber(String name1, String name2) {
        int num1 = extractFirstNumber(name1);
        int num2 = extractFirstNumber(name2);

        return Integer.compare(num1, num2);
    }

    /**
     * 提取字符串中第一个连续的数字
     */
    private int extractFirstNumber(String str) {
        StringBuilder number = new StringBuilder();
        for (char c : str.toCharArray()) {
            if (Character.isDigit(c)) {
                number.append(c);
            } else if (!number.isEmpty()) {
                // 遇到非数字字符且已经有数字了，就停止
                break;
            }
        }
        try {
            return !number.isEmpty() ? Integer.parseInt(number.toString()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public List<TreeResponse> treeUid(List<NsfzTree> treeList){
        List<TreeResponse> response = new ArrayList<>();
        List<NsfzTree> list = treeList.parallelStream()
                .filter(tree -> tree.getParentUid() == null || tree.getParentUid().isEmpty())
                .toList();

        for (NsfzTree tree : list) {
            TreeResponse treeResponse = new TreeResponse();
            treeResponse.setId(tree.getUid());
            treeResponse.setName(tree.getName());
            treeResponse.setType(tree.getType());
            treeResponse.setIssue2(tree.getIssue2());
            treeResponse.setIssue3(tree.getIssue3());
            treeResponse.setIssue1(tree.getIssue1());
            treeResponse.setParentId(tree.getParentUid());
            treeResponse.setDeep(tree.getDeep());
            treeResponse.setChildren(new ArrayList<>());
            response.add(treeResponse);
            buildTree(treeList, tree.getUid(), treeResponse);
        }
        return response;
    }

    public void buildTree(List<NsfzTree> treeList, String rootUid, TreeResponse treeResponse) {
        Set<String> visitedUids = new HashSet<>();
        handleUid(treeList, rootUid, treeResponse, visitedUids);
    }

    private void handleUid(List<NsfzTree> treeList, String parentUid, TreeResponse treeResponse, Set<String> visitedUids) {
        if (visitedUids.contains(parentUid)) {
            return;
        }
        visitedUids.add(parentUid);

        if (treeResponse == null) {
            return;
        }
        List<TreeResponse> response = new ArrayList<>();
        treeResponse.setChildren(response);

        List<NsfzTree> list = treeList.parallelStream()
                .filter(tree -> tree != null &&
                        tree.getParentUid() != null &&
                        tree.getParentUid().equals(parentUid))
                .toList();

        for (NsfzTree tree : list) {
            if (visitedUids.contains(tree.getUid())) {
                continue;
            }
            TreeResponse childTreeResponse = new TreeResponse();
            childTreeResponse.setId(tree.getUid());
            childTreeResponse.setName(tree.getName());
            childTreeResponse.setDeep(tree.getDeep());
            childTreeResponse.setIssue2(tree.getIssue2());
            childTreeResponse.setIssue3(tree.getIssue3());
            childTreeResponse.setIssue1(tree.getIssue1());
            childTreeResponse.setType(tree.getType());
            childTreeResponse.setParentId(tree.getParentUid());
            childTreeResponse.setChildren(new ArrayList<>());
            response.add(childTreeResponse);
            handleUid(treeList, tree.getUid(), childTreeResponse, new HashSet<>(visitedUids));
        }
        response.sort(this::compareTreeResponseNodes);
    }

    @Transactional(rollbackFor = Exception.class)
    public void insert(List<NsfzTree> jsdTreeList) {
        if (jsdTreeList == null || jsdTreeList.isEmpty()) {
            return;
        }

        // 先删除数据库中的所有数据
        baseMapper.delete(new LambdaQueryWrapper<NsfzTree>());

        // 然后批量插入新数据
        saveBatch(jsdTreeList);
    }


    /**
     * 生成唯一键，基于uid和parentUid
     */
    private String generateUniqueKey(String uid, String parentUid) {
        return uid + "_" + (parentUid != null ? parentUid : "");
    }

    /**
     * 比较两个JsdTree对象是否数据发生了变化
     */
    private boolean isDataChanged(NsfzTree existing, NsfzTree incoming) {
        return !Objects.equals(existing.getName(), incoming.getName()) ||
                !Objects.equals(existing.getType(), incoming.getType()) ||
                !Objects.equals(existing.getUid(), incoming.getUid()) ||
                !Objects.equals(existing.getParentUid(), incoming.getParentUid()) ||
                !Objects.equals(existing.getDeep(), incoming.getDeep());
    }

    public List<String> findNodeList(String nodeId) {
        List<String> result = new ArrayList<>();
        List<NsfzTree> treeList = baseMapper.selectList(new LambdaQueryWrapper<NsfzTree>());

        // 构建父子关系映射
        Map<String, List<NsfzTree>> parentChildMap = treeList.stream()
                .filter(tree -> tree.getParentUid() != null)
                .collect(Collectors.groupingBy(NsfzTree::getParentUid));


        collectChildIdsJsd(nodeId, parentChildMap, result);
        result.add(nodeId);
        return result;
    }

    private void collectChildIdsJsd(String parentId, Map<String, List<NsfzTree>> parentChildMap, List<String> result) {
        List<NsfzTree> children = parentChildMap.getOrDefault(parentId, Collections.emptyList());
        for (NsfzTree child : children) {
            result.add(String.valueOf(child.getUid()));
            collectChildIdsJsd(String.valueOf(child.getUid()), parentChildMap, result);
        }

    }

    /**
     * 根据组织ID获取完整的组织路径名称，用'/'分隔
     * 优化：一次性加载所有组织数据，避免递归查询数据库
     *
     * @param nodeId 组织节点ID
     * @return 完整的组织路径名称，例如："公司/部门/小组"
     */
    public String getOrganizationPath(String nodeId) {
        if (nodeId == null || nodeId.isEmpty()) {
            return "";
        }

        // 一次性获取所有组织数据
        List<NsfzTree> allTrees = baseMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, NsfzTree> treeMap = allTrees.stream()
                .collect(Collectors.toMap(NsfzTree::getUid, tree -> tree, (existing, replacement) -> existing));

        // 获取当前节点信息
        NsfzTree currentNode = treeMap.get(nodeId);
        if (currentNode == null) {
            return "";
        }

        // 构建路径
        List<String> pathParts = new ArrayList<>();
        buildOrganizationPathOptimized(currentNode, treeMap, pathParts);

        // 反转路径部分，因为是从下往上构建的
        Collections.reverse(pathParts);
        return String.join("/", pathParts);
    }

    /**
     * 优化的递归构建组织路径方法 - 使用内存中的数据
     */
    private void buildOrganizationPathOptimized(NsfzTree node, Map<String, NsfzTree> treeMap, List<String> pathParts) {
        if (node == null) {
            return;
        }

        // 添加当前节点名称到路径
        pathParts.add(node.getName());

        // 如果有父节点，继续递归
        if (node.getParentUid() != null && !node.getParentUid().isEmpty()) {
            NsfzTree parentNode = treeMap.get(node.getParentUid());
            if (parentNode != null) {
                buildOrganizationPathOptimized(parentNode, treeMap, pathParts);
            }
        }
    }

    /**
     * 批量获取多个组织节点的完整路径名称
     * 优化：一次性加载所有组织数据
     *
     * @param nodeIds 组织节点ID列表
     * @return Map<节点ID, 完整路径名称>
     */
    public Map<String, String> getOrganizationPaths(List<String> nodeIds) {
        if (nodeIds == null || nodeIds.isEmpty()) {
            return new HashMap<>();
        }

        // 一次性获取所有组织数据
        List<NsfzTree> allTrees = baseMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, NsfzTree> treeMap = allTrees.stream()
                .collect(Collectors.toMap(NsfzTree::getUid, tree -> tree, (existing, replacement) -> existing));

        Map<String, String> result = new HashMap<>();
        for (String nodeId : nodeIds) {
            String path = buildPathFromTreeMap(nodeId, treeMap);
            result.put(nodeId, path);
        }

        return result;
    }

    /**
     * 从已加载的树映射中构建路径
     */
    private String buildPathFromTreeMap(String nodeId, Map<String, NsfzTree> treeMap) {
        NsfzTree currentNode = treeMap.get(nodeId);
        if (currentNode == null) {
            return "";
        }

        List<String> pathParts = new ArrayList<>();
        Set<String> visited = new HashSet<>(); // 防止循环引用
        buildPathFromTreeMapRecursive(currentNode, treeMap, pathParts, visited);

        Collections.reverse(pathParts);
        return String.join("/", pathParts);
    }

    /**
     * 递归构建路径（防止循环引用）
     */
    private void buildPathFromTreeMapRecursive(NsfzTree node, Map<String, NsfzTree> treeMap,
                                               List<String> pathParts, Set<String> visited) {
        if (node == null || visited.contains(node.getUid())) {
            return;
        }

        visited.add(node.getUid());
        pathParts.add(node.getName());

        if (node.getParentUid() != null && !node.getParentUid().isEmpty()) {
            NsfzTree parentNode = treeMap.get(node.getParentUid());
            if (parentNode != null) {
                buildPathFromTreeMapRecursive(parentNode, treeMap, pathParts, visited);
            }
        }
    }

    private void setIssueFields(NsfzTree tree, NsfzTreeDto dto) {
    if (dto != null) {
            tree.setIssue1(dto.getIssue1());
            tree.setIssue2(dto.getIssue2());
            tree.setIssue3(dto.getIssue3());
        }
    }

    public void init(Map<String,NsfzTreeDto> map) {
        nsfzTreeMapper.deleteAll();

        NsfzTree nsfzTree=new NsfzTree();
        nsfzTree.setUid("0");
        nsfzTree.setName("南师附中");
        nsfzTree.setType("1");
        nsfzTree.setDeep(0);
        setIssueFields(nsfzTree, map.get("0"));
        nsfzTree.setParentId(null);
        nsfzTree.setParentUid(null);
        baseMapper.insert(nsfzTree);

        NsfzTree nsfzTreeV1=new NsfzTree();
        nsfzTreeV1.setUid("1");
        nsfzTreeV1.setName("教职工");
        nsfzTreeV1.setType("1");
        nsfzTreeV1.setDeep(1);
        nsfzTreeV1.setParentUid("0");
        setIssueFields(nsfzTreeV1, map.get("1"));
        baseMapper.insert(nsfzTreeV1);

        NsfzTree nsfzTreeV2=new NsfzTree();
        nsfzTreeV2.setUid("111");
        nsfzTreeV2.setName("学生");
        nsfzTreeV2.setType("1");
        nsfzTreeV2.setDeep(1);
        nsfzTreeV2.setParentUid("0");
        setIssueFields(nsfzTreeV2, map.get("111"));
        baseMapper.insert(nsfzTreeV2);

        NsfzTree nsfzTreeV3=new NsfzTree();
        nsfzTreeV3.setUid("111-1");
        nsfzTreeV3.setName("高一");
        nsfzTreeV3.setType("1");
        nsfzTreeV3.setDeep(2);
        nsfzTreeV3.setParentUid("111");
        setIssueFields(nsfzTreeV3, map.get("111-1"));
        baseMapper.insert(nsfzTreeV3);

        NsfzTree nsfzTreeV4=new NsfzTree();
        nsfzTreeV4.setUid("111-2");
        nsfzTreeV4.setName("高二");
        nsfzTreeV4.setType("1");
        nsfzTreeV4.setDeep(2);
        nsfzTreeV4.setParentUid("111");
        setIssueFields(nsfzTreeV4, map.get("111-2"));
        baseMapper.insert(nsfzTreeV4);

        NsfzTree nsfzTreeV5=new NsfzTree();
        nsfzTreeV5.setUid("111-3");
        nsfzTreeV5.setName("高三");
        nsfzTreeV5.setType("1");
        nsfzTreeV5.setDeep(2);
        nsfzTreeV5.setParentUid("111");
        setIssueFields(nsfzTreeV4, map.get("111-3"));
        baseMapper.insert(nsfzTreeV5);
    }

    public void initV1(List<FlyDept> flyDeptList,Long initedV2,String parentIdUid,Map<String,NsfzTreeDto> map) {
        for (FlyDept flyDept : flyDeptList) {
            NsfzTree nsfzTree=new NsfzTree();
            nsfzTree.setUid(flyDept.getId());
            nsfzTree.setName(flyDept.getDepartmentName());
            nsfzTree.setParentUid(parentIdUid);
            nsfzTree.setParentId(initedV2);
            nsfzTree.setType("1");
            nsfzTree.setDeep(2);
            setIssueFields(nsfzTree, map.get(flyDept.getId()));
            baseMapper.insert(nsfzTree);
        }
    }
    public Long initV2(FlyDept flyDeptList,Map<String,NsfzTreeDto> map) {
        NsfzTree nsfzTree=new NsfzTree();
        nsfzTree.setUid(flyDeptList.getId());
        nsfzTree.setName(flyDeptList.getDepartmentName());
        nsfzTree.setParentUid("1");
        setIssueFields(nsfzTree, map.get(flyDeptList.getId()));
        nsfzTree.setType("1");
        nsfzTree.setDeep(2);
        baseMapper.insert(nsfzTree);
        return nsfzTree.getId();
    }

    public String initV4(FlyClass flyClass,String parentUid,Map<String,NsfzTreeDto> map) {
        NsfzTree nsfzTree=new NsfzTree();
        nsfzTree.setUid(flyClass.getId());
        nsfzTree.setName(flyClass.getClassName());
        nsfzTree.setParentUid(parentUid);
        setIssueFields(nsfzTree, map.get(flyClass.getId()));
        nsfzTree.setType("1");
        nsfzTree.setDeep(3);
        baseMapper.insert(nsfzTree);
        return flyClass.getId();
    }

    public List<String> issue1List() {
        return baseMapper.selectList(new QueryWrapper<NsfzTree>()
                .lambda()
                .eq(NsfzTree::getIssue1, "1")
        ).stream().map(NsfzTree::getUid).collect(Collectors.toList());
    }
}
