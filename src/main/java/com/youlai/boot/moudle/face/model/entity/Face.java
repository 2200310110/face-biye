package com.youlai.boot.moudle.face.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:30
 */
@TableName(value = "tb_user")
@Getter
@Setter
public class Face extends BaseEntity {

    private String avatar;

    private String name;

    private String number;

    private String type;

    private String state;

    private String studentId;

    private String idCard;

    private String cardNumber;

    private String mobile;

    private String nodeId;
}
