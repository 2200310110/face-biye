package com.youlai.boot.moudle.syn.jsd.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@TableName("tb_jsd_person_history")
@Getter
@Setter
public class JsdPersonHistory extends BaseEntity {
    private Long jsdPersonId; // 关联的人员ID
    private String fieldName; // 字段名称
    private String oldValue;  // 旧值
    private String newValue;  // 新值
    private String changeType; // 变更类型：INSERT, UPDATE, DELETE
    private String operator;   // 操作人
    private Date changeTime;   // 变更时间
}

