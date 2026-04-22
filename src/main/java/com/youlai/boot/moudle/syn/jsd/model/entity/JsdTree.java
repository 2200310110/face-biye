package com.youlai.boot.moudle.syn.jsd.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@TableName(value = "tb_jsd_tree")
@Getter
@Setter
public class JsdTree extends BaseEntity {

    private String name;

    private String type;

    private Integer deep;

    private Long parentId;

    private String uid;

    private String parentUid;
}
