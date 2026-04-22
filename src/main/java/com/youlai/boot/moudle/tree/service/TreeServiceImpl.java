package com.youlai.boot.moudle.tree.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.tree.mapper.TreeMapper;
import com.youlai.boot.moudle.tree.model.entity.Tree;
import com.youlai.boot.moudle.tree.model.request.TreeRequest;
import com.youlai.boot.moudle.tree.model.response.TreeResponse;
import com.youlai.boot.moudle.tree.service.impl.TreeService;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:11
 */
@Service
public class TreeServiceImpl extends ServiceImpl<TreeMapper, Tree> implements TreeService {

    @Resource
    private TreeMapper treeMapper;

    @Resource
    private VariableService variableService;

    @Override
    public Map<Long, String> treeMap(Integer type) {
        List<Tree> treeList = treeMapper.selectList(new LambdaQueryWrapper<Tree>()
                .eq(type != null, Tree::getType, type));
        return buildPathMap(treeList);
    }

    @Override
    public List<String> findNodeList(String nodeId) {
        // 递归查找所有子节点ID
        List<String> result = new ArrayList<>();
        List<Variable> jsdTreeType = variableService.findByDataId("jsdTreeNodeQuery");
        Tree selectById;
        if (!jsdTreeType.isEmpty() && jsdTreeType.get(0).getCode().equals("1")){
            selectById = treeMapper.selectOne(new QueryWrapper<Tree>().lambda().eq(Tree::getUid, nodeId));
            List<Tree> treeList = treeMapper.selectList(new LambdaQueryWrapper<Tree>()
                    .eq(Tree::getType, selectById.getType()));

            // 构建父子关系映射
            Map<String, List<Tree>> parentChildMap = treeList.stream()
                    .filter(tree -> tree.getParentUid() != null)
                    .collect(Collectors.groupingBy(Tree::getParentUid));


            collectChildIdsJsd(nodeId, parentChildMap, result);
            result.add(nodeId);
            return result;
        }else {
            selectById = treeMapper.selectById(nodeId);
            List<Tree> treeList = treeMapper.selectList(new LambdaQueryWrapper<Tree>()
                    .eq(Tree::getType, selectById.getType()));

            // 构建父子关系映射
            Map<String, List<Tree>> parentChildMap = treeList.stream()
                    .filter(tree -> tree.getParentId() != null)
                    .collect(Collectors.groupingBy(n->String.valueOf(n.getParentId())));


            collectChildIds(nodeId, parentChildMap, result);
            result.add(nodeId);
            return result;
        }
    }

    @Override
    public List<Tree> all(Integer type) {
        return treeMapper.selectList(new LambdaQueryWrapper<Tree>()
                .eq(type != null, Tree::getType, type));
    }

    @Override
    public Long add(String name, Integer type , Integer deep , Long parentId ,String uid) {
        Tree tree = new Tree();
        tree.setName(name);
        tree.setType(type);
        tree.setDeep(deep);
        tree.setParentId(parentId);
        tree.setUid(uid);
        treeMapper.insert(tree);
        return tree.getId();
    }

    @Override
    public void deleteByType(Integer integer) {
        treeMapper.delete(new LambdaQueryWrapper<Tree>()
                .eq(Tree::getType, integer));
    }

    @Override
    public void batchInsert(List<Tree> list) {
        int batchSize = 500;
        int totalSize = list.size();

        for (int i = 0; i < totalSize; i += batchSize) {
            int endIndex = Math.min(i + batchSize, totalSize);
            List<Tree> batchList = list.subList(i, endIndex);
            saveBatch(batchList);
        }
    }

    private void collectChildIds(String parentId, Map<String, List<Tree>> parentChildMap, List<String> result) {
        List<Tree> children = parentChildMap.getOrDefault(parentId, Collections.emptyList());
        for (Tree child : children) {
            result.add(String.valueOf(child.getId()));
            collectChildIds(String.valueOf(child.getId()), parentChildMap, result);
        }
    }

    private void collectChildIdsJsd(String parentId, Map<String, List<Tree>> parentChildMap, List<String> result) {
        List<Tree> children = parentChildMap.getOrDefault(parentId, Collections.emptyList());
        for (Tree child : children) {
            result.add(String.valueOf(child.getUid()));
            collectChildIdsJsd(String.valueOf(child.getUid()), parentChildMap, result);
        }
    }

    public Map<Long, String> buildPathMap(List<Tree> treeList) {
        Map<Long, Tree> treeMap = treeList.stream()
                .collect(Collectors.toMap(Tree::getId, Function.identity()));
        Map<Long, String> pathMap = new HashMap<>();
        for (Tree tree : treeList) {
            String fullPath = buildFullPath(tree, treeMap);
            pathMap.put(tree.getId(), fullPath);
        }
        return pathMap;
    }

    private String buildFullPath(Tree tree, Map<Long, Tree> treeMap) {
        StringBuilder path = new StringBuilder(tree.getName());
        Tree current = tree;
        while (current.getParentId() != null && current.getParentId() != 0L) {
            Tree parent = treeMap.get(current.getParentId());
            if (parent == null) {
                break;
            }
            path.insert(0, parent.getName() + "/");
            current = parent;
        }
        return path.toString();
    }

    @Override
    public Object list(TreeRequest request) {
        List<Variable> jsdTreeType = variableService.findByDataId("jsdTreeType");
        if (jsdTreeType != null && jsdTreeType.size() ==1 && jsdTreeType.get(0).getCode().equals("1")){
            List<Tree> treeList = treeMapper.selectList(new LambdaQueryWrapper<Tree>()
                    .eq(request.getDeep() !=null, Tree::getDeep, request.getDeep())
            );
            return treeUid(treeList);
        }
        List<Tree> treeList = treeMapper.selectList(new LambdaQueryWrapper<Tree>()
                .eq(request.getDeep() !=null, Tree::getDeep, request.getDeep())
                .eq(request.getType() != null, Tree::getType, request.getType()));
        return tree(treeList);
    }

    public List<TreeResponse> tree(List<Tree> treeList){
        List<TreeResponse> response = new ArrayList<>();
        List<Tree> list = treeList.parallelStream().filter(tree -> tree.getParentId() == 0L).toList();
        for (Tree tree : list) {
            TreeResponse treeResponse = new TreeResponse();
            treeResponse.setId(String.valueOf(tree.getId()));
            treeResponse.setName(tree.getName());
            treeResponse.setType(String.valueOf(tree.getType()));
            treeResponse.setParentId(String.valueOf(0L));
            treeResponse.setDeep(tree.getDeep());
            treeResponse.setChildren(new ArrayList<>());
            response.add(treeResponse);
            handle(treeList,tree.getId(),treeResponse);
        }
        return response;
    }

    public void handle(List<Tree> treeList, Long parentId, TreeResponse treeResponse) {
        if (treeList == null || treeResponse == null) {
            return;
        }
        List<TreeResponse> response = new ArrayList<>();
        treeResponse.setChildren(response);
        List<Tree> list = treeList.parallelStream()
                .filter(tree -> tree != null &&
                        tree.getParentId() != null &&
                        tree.getParentId().equals(parentId) &&
                        !tree.getId().equals(parentId))
                .toList();
        for (Tree tree : list) {
            TreeResponse childTreeResponse = new TreeResponse();
            childTreeResponse.setId(String.valueOf(tree.getId()));
            childTreeResponse.setName(tree.getName());
            treeResponse.setDeep(tree.getDeep());
            childTreeResponse.setType(String.valueOf(tree.getType()));
            childTreeResponse.setParentId(String.valueOf(parentId));
            childTreeResponse.setChildren(new ArrayList<>());
            response.add(childTreeResponse);
            handle(treeList, tree.getId(), childTreeResponse);
        }
    }

    public List<TreeResponse> treeUid(List<Tree> treeList){
        List<TreeResponse> response = new ArrayList<>();
        // 使用 parentUid 为 null 或空字符串的节点作为根节点
        List<Tree> list = treeList.parallelStream()
                .filter(tree -> tree.getParentUid() == null || tree.getParentUid().isEmpty())
                .toList();

        for (Tree tree : list) {
            TreeResponse treeResponse = new TreeResponse();
            treeResponse.setId(tree.getUid());
            treeResponse.setName(tree.getName());
            treeResponse.setType(String.valueOf(tree.getType()));
            treeResponse.setParentId(tree.getParentUid()); // 保持原有parentId
            treeResponse.setDeep(tree.getDeep());
            treeResponse.setChildren(new ArrayList<>());
            response.add(treeResponse);
            buildTree(treeList, tree.getUid(), treeResponse); // 使用uid作为父节点标识
        }
        return response;
    }

    // 修改方法签名，添加已访问集合参数
    private void handleUid(List<Tree> treeList, String parentUid, TreeResponse treeResponse, Set<String> visitedUids) {
        if (visitedUids.contains(parentUid)) {
            return;
        }
        visitedUids.add(parentUid);

        if (treeResponse == null) {
            return;
        }
        List<TreeResponse> response = new ArrayList<>();
        treeResponse.setChildren(response);

        List<Tree> list = treeList.parallelStream()
                .filter(tree -> tree != null &&
                        tree.getParentUid() != null &&
                        tree.getParentUid().equals(parentUid))
                .toList();

        for (Tree tree : list) {
            if (visitedUids.contains(tree.getUid())) {
                continue;
            }
            TreeResponse childTreeResponse = new TreeResponse();
            childTreeResponse.setId(tree.getUid());
            childTreeResponse.setName(tree.getName());
            childTreeResponse.setDeep(tree.getDeep());
            childTreeResponse.setType(String.valueOf(tree.getType()));
            childTreeResponse.setParentId(tree.getParentUid());
            childTreeResponse.setChildren(new ArrayList<>());
            response.add(childTreeResponse);
            handleUid(treeList, tree.getUid(), childTreeResponse, new HashSet<>(visitedUids));
        }
    }

    public void buildTree(List<Tree> treeList, String rootUid, TreeResponse treeResponse) {
        Set<String> visitedUids = new HashSet<>();
        handleUid(treeList, rootUid, treeResponse, visitedUids);
    }


}
