package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.Data;
import java.util.List;

/**
 * 更新人员信息请求类
 */
@Data
public class UpdatePerson {

    /**
     * 用户UUID
     */
    private String uuid;

    /**
     * 用户名, 长度:[1,100]
     */
    private String name;

    /**
     * 性别, 0 未知, 1 男, 2 女
     */
    private Integer sex;

    /**
     * 用户识别照片的uri
     */
    private String imageUri;

    /**
     * 头像uri
     */
    private String profilePhotoUri;

    /**
     * 个性签名
     */
    private String autograph;

    /**
     * 唯一标识, 若填写需要保证唯一, 格式:最大40位数字、字母和ascii码的字符
     */
    private String uniqueIdentify;

    /**
     * 员工编码,员工可填,若填写需保证唯一, 格式: 允许大小写英文字母,数字, 长度:[1,32]
     */
    private String code;

    /**
     * 身份证号, 格式:允许大小写英文字母,数字, 长度:[1,32]
     */
    private String identifyNum;

    /**
     * 访客所属单位, 访客可填, 格式:汉字,大小写英文字母,数字, 长度: [1,40]
     */
    private String visitFirm;

    /**
     * 拜访起始时间(时间戳,毫秒), 访客必填 或 员工入职日期
     */
    private Integer visitStartTimeStamp;

    /**
     * 拜访结束时间(时间戳,毫秒), 访客必填 或 员工离职日期
     */
    private Integer visitEndTimeStamp;

    /**
     * 入职时间(时间戳, 毫秒), 基础人员填写生效，其他填写不生效
     */
    private Integer entryTimeStamp;

    /**
     * 拜访原因, 访客可填,格式: 任意字符, 长度: [1, 255]
     */
    private String visitReason;

    /**
     * 受访人的uuid, 访客必填
     */
    private String visitedUuid;

    /**
     * 访客类型, 访客可填, 1 普通访客, 2 VIP
     */
    private Integer visitType;

    /**
     * 邮箱, 格式: 符合一般邮箱格式即可
     */
    private String email;

    /**
     * 手机号, 格式:数字, 长度:[6,18]
     */
    private String phone;

    /**
     * 卡号,如果存在不能修改,若填写需保证唯一, 格式: 数字;加密方式为只读物理卡号时，取值范围[0,4294967295];加密方式为非只读物理卡号时，如果卡号位数为8，取值范围为[0, 16777215],如果卡号位数为10，取值范围为[0, 4294967295]
     */
    private String cardNum;

    /**
     * 卡片生效日期，精确到天，格式为yyyy-MM-dd
     */
    private String cardBegin;

    /**
     * 卡片失效日期，精确到天，格式为yyyy-MM-dd
     */
    private String cardEnd;

    /**
     * 密码, 员工可填,格式: 数字, 长度:[4,6]
     */
    private String password;

    /**
     * 职位, 员工可填,格式: 任意字符, 长度: [0,64]
     */
    private String postion;

    /**
     * 生日(时间戳,毫秒)
     */
    private Integer birthdayStamp;

    /**
     * 备注, 格式: 任意字符, 长度:[0,255]
     */
    private String ext;

    /**
     * 加入的组集合
     */
    private List<String> groupList;

    /**
     * 人员标签(身份)
     */
    private List<String> tagList;

    /**
     * 组织UUID
     */
    private String orgUuid;

    /**
     * 人员楼层
     */
    private PersonFloor personFloor;

    /**
     * 左掌纹图片uri
     */
    private String palmPrintsLeftUri;

    /**
     * 右掌纹图片uri
     */
    private String palmPrintsRightUri;

    /**
     * 左掌纹IR uri
     */
    private String palmPrintsLeftIrUri;

    /**
     * 右掌纹IR uri
     */
    private String palmPrintsRightIrUri;

    /**
     * 人员楼层信息
     */
    @Data
    public static class PersonFloor {

        /**
         * 默认楼层
         */
        private List<Integer> defaultFloors;

        /**
         * 权限楼层
         */
        private List<Integer> authFloors;
    }
}
