package com.youlai.boot.moudle.variable.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@TableName(value = "tb_variable")
@Getter
@Setter
public class Variable extends BaseEntity {

    private String name;

    private String code;

    private String dateId;

    private String paramCode1;

    private String paramCode2;

    private String paramCode3;

    private String remark;
}
