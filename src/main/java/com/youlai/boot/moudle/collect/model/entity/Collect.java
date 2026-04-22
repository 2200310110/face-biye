package com.youlai.boot.moudle.collect.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;


@TableName(value = "tb_collect")
@Getter
@Setter
public class Collect extends BaseEntity {

    private String avatar;

    private Long userId;

    private String name;

    private String number;

    private String type;

    /**
     * 后台上传 1
     * 后台警换 2
     * 人证采集 3
     * 移动上传 4
     * 移动替换 5
     */
    private String collectType;

    private String studentId;

    private String idCard;

    private String mobile;
}
