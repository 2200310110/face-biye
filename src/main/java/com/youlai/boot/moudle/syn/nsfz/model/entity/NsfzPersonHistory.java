package com.youlai.boot.moudle.syn.nsfz.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@TableName("tb_nsfz_person_history")
@Getter
@Setter
public class NsfzPersonHistory extends BaseEntity {
    @TableField("nsfz_person_id")
    private Long nsfzPersonId; // 关联的人员ID
    private String fieldName; // 字段名称
    private String oldValue;  // 旧值
    private String newValue;  // 新值
    private String changeType; // 变更类型：INSERT, UPDATE, DELETE
    private String operator;   // 操作人
    private Date changeTime;   // 变更时间
}

