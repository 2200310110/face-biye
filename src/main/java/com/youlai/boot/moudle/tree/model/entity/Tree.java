package com.youlai.boot.moudle.tree.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:30
 */
@TableName(value = "tb_tree")
@Getter
@Setter
public class Tree extends BaseEntity {

    private String name;

    private Integer type;

    private Integer deep;

    private Long parentId;

    private String uid;

    private String parentUid;
}
