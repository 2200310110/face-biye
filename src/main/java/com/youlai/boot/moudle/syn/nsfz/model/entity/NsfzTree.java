package com.youlai.boot.moudle.syn.nsfz.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@TableName(value = "tb_nsfz_tree")
@Getter
@Setter
public class NsfzTree extends BaseEntity {

    private String name;

    private String type;

    private Integer deep;

    private Long parentId;

    private String uid;

    private String parentUid;

    private String issue1;

    private String issue2;

    private String issue3;
}
