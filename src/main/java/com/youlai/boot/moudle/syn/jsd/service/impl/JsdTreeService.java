package com.youlai.boot.moudle.syn.jsd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.syn.jsd.mapper.JsdTreeMapper;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdTree;
import com.youlai.boot.moudle.tree.model.response.TreeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JsdTreeService extends ServiceImpl<JsdTreeMapper, JsdTree> {

    public Object tree() {
        List<JsdTree> treeList = baseMapper.selectList(new LambdaQueryWrapper<JsdTree>());
        return treeUid(treeList);
    }

    public List<TreeResponse> treeUid(List<JsdTree> treeList){
        List<TreeResponse> response = new ArrayList<>();
        List<JsdTree> list = treeList.parallelStream()
                .filter(tree -> tree.getParentUid() == null || tree.getParentUid().isEmpty())
                .toList();

        for (JsdTree tree : list) {
            TreeResponse treeResponse = new TreeResponse();
            treeResponse.setId(tree.getUid());
            treeResponse.setName(tree.getName());
            treeResponse.setType(tree.getType());
            treeResponse.setParentId(tree.getParentUid()); // 保持原有parentId
            treeResponse.setDeep(tree.getDeep());
            treeResponse.setChildren(new ArrayList<>());
            response.add(treeResponse);
            buildTree(treeList, tree.getUid(), treeResponse); // 使用uid作为父节点标识
        }
        return response;
    }

    public void buildTree(List<JsdTree> treeList, String rootUid, TreeResponse treeResponse) {
        Set<String> visitedUids = new HashSet<>();
        handleUid(treeList, rootUid, treeResponse, visitedUids);
    }

    private void handleUid(List<JsdTree> treeList, String parentUid, TreeResponse treeResponse, Set<String> visitedUids) {
        if (visitedUids.contains(parentUid)) {
            return;
        }
        visitedUids.add(parentUid);

        if (treeResponse == null) {
            return;
        }
        List<TreeResponse> response = new ArrayList<>();
        treeResponse.setChildren(response);

        List<JsdTree> list = treeList.parallelStream()
                .filter(tree -> tree != null &&
                        tree.getParentUid() != null &&
                        tree.getParentUid().equals(parentUid))
                .toList();

        for (JsdTree tree : list) {
            if (visitedUids.contains(tree.getUid())) {
                continue;
            }
            TreeResponse childTreeResponse = new TreeResponse();
            childTreeResponse.setId(tree.getUid());
            childTreeResponse.setName(tree.getName());
            childTreeResponse.setDeep(tree.getDeep());
            childTreeResponse.setType(tree.getType());
            childTreeResponse.setParentId(tree.getParentUid());
            childTreeResponse.setChildren(new ArrayList<>());
            response.add(childTreeResponse);
            handleUid(treeList, tree.getUid(), childTreeResponse, new HashSet<>(visitedUids));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void insert(List<JsdTree> jsdTreeList) {
        if (jsdTreeList == null || jsdTreeList.isEmpty()) {
            return;
        }

        // 先删除数据库中的所有数据
        baseMapper.delete(new LambdaQueryWrapper<JsdTree>());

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
    private boolean isDataChanged(JsdTree existing, JsdTree incoming) {
        return !Objects.equals(existing.getName(), incoming.getName()) ||
                !Objects.equals(existing.getType(), incoming.getType()) ||
                !Objects.equals(existing.getUid(), incoming.getUid()) ||
                !Objects.equals(existing.getParentUid(), incoming.getParentUid()) ||
                !Objects.equals(existing.getDeep(), incoming.getDeep());
    }

    public List<String> findNodeList(String nodeId) {
        List<String> result = new ArrayList<>();
        List<JsdTree> treeList = baseMapper.selectList(new LambdaQueryWrapper<JsdTree>());

        // 构建父子关系映射
        Map<String, List<JsdTree>> parentChildMap = treeList.stream()
                .filter(tree -> tree.getParentUid() != null)
                .collect(Collectors.groupingBy(JsdTree::getParentUid));


        collectChildIdsJsd(nodeId, parentChildMap, result);
        result.add(nodeId);
        return result;
    }

    private void collectChildIdsJsd(String parentId, Map<String, List<JsdTree>> parentChildMap, List<String> result) {
        List<JsdTree> children = parentChildMap.getOrDefault(parentId, Collections.emptyList());
        for (JsdTree child : children) {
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
        List<JsdTree> allTrees = baseMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, JsdTree> treeMap = allTrees.stream()
                .collect(Collectors.toMap(JsdTree::getUid, tree -> tree, (existing, replacement) -> existing));

        // 获取当前节点信息
        JsdTree currentNode = treeMap.get(nodeId);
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
    private void buildOrganizationPathOptimized(JsdTree node, Map<String, JsdTree> treeMap, List<String> pathParts) {
        if (node == null) {
            return;
        }

        // 添加当前节点名称到路径
        pathParts.add(node.getName());

        // 如果有父节点，继续递归
        if (node.getParentUid() != null && !node.getParentUid().isEmpty()) {
            JsdTree parentNode = treeMap.get(node.getParentUid());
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
        List<JsdTree> allTrees = baseMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, JsdTree> treeMap = allTrees.stream()
                .collect(Collectors.toMap(JsdTree::getUid, tree -> tree, (existing, replacement) -> existing));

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
    private String buildPathFromTreeMap(String nodeId, Map<String, JsdTree> treeMap) {
        JsdTree currentNode = treeMap.get(nodeId);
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
    private void buildPathFromTreeMapRecursive(JsdTree node, Map<String, JsdTree> treeMap,
                                               List<String> pathParts, Set<String> visited) {
        if (node == null || visited.contains(node.getUid())) {
            return;
        }

        visited.add(node.getUid());
        pathParts.add(node.getName());

        if (node.getParentUid() != null && !node.getParentUid().isEmpty()) {
            JsdTree parentNode = treeMap.get(node.getParentUid());
            if (parentNode != null) {
                buildPathFromTreeMapRecursive(parentNode, treeMap, pathParts, visited);
            }
        }
    }

}
