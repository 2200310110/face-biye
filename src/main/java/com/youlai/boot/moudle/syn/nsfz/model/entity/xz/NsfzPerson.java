package com.youlai.boot.moudle.syn.nsfz.model.entity.xz;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@TableName(value = "tb_nsfz_person")
@Getter
@Setter
public class NsfzPerson extends BaseEntity {

    private String avatar;

    private String name;

    private String number;

    private String personType;

    private String sex;

    private String idCard;

    private String mobile;

    private String cardNumber;

    private String address;

    private String nodeId;

    private String studentId;

    //删除标识 0-未删除 1-已删除
    private Integer isDeleted;

    //异常标识 0-正常 1-异常
    private Integer abnormal;

    //版本号
    private String version;

    //唯一标识  盘古
    private String uuid;

    private String pangGuAvatar;
}
