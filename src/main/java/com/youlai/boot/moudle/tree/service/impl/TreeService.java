package com.youlai.boot.moudle.tree.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.tree.mapper.TreeMapper;
import com.youlai.boot.moudle.tree.model.entity.Tree;
import com.youlai.boot.moudle.tree.model.request.TreeRequest;

import java.util.List;
import java.util.Map;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:11
 */
public interface TreeService  {

    Object list(TreeRequest request);

    Map<Long, String> treeMap(Integer type);

    List<String> findNodeList(String nodeId);

    List<Tree> all(Integer type);

    Long add(String name, Integer type , Integer deep , Long parentId ,String uid);

    void deleteByType(Integer integer);

    void batchInsert(List<Tree> list);
}
