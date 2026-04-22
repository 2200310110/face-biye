package com.youlai.boot.moudle.pangu.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@TableName(value = "tb_person_info")
@Getter
@Setter
public class PersonInfo extends BaseEntity {

    private String number;

    private String uuid;

    private String issuePerson;

    private String remarkPerson;

    private String issueFace;

    private String remarkFace;

    private Long serverId;
}