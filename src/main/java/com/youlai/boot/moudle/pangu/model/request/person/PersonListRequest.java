package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.Data;

@Data
public class PersonListRequest {

    /**
     * 分页页码，默认为 1
     */
    private Integer pageNum;

    /**
     * 分页大小，默认为 20
     */
    private Integer pageSize;

    /**
     * 用户类别, 1 员工 2访客 3关注人员
     */
    private Integer type;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 身份证号
     */
    private String identifyNum;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 员工编号
     */
    private String code;

    /**
     * 卡号
     */
    private String cardNum;

    /**
     * 唯一标识
     */
    private String uniqueIdentify;

    /**
     * 员工入职日期最小值(时间戳,毫秒)
     */
    private Long staffEntryMinStamp;

    /**
     * 员工入职日期最大值(时间戳,毫秒)
     */
    private Long staffEntryMaxStamp;

    /**
     * 访客创建日期最小值(时间戳,毫秒)
     */
    private Long visitorCreateMinStamp;

    /**
     * 访客创建日期最大值(时间戳,毫秒)
     */
    private Long visitorCreateMaxStamp;

    /**
     * 访客类型(1 普通访客, 2 VIP访客)
     */
    private Integer visitType;

    /**
     * 受访员工姓名
     */
    private String visitedName;

    /**
     * 组织uuid
     */
    private String orgUuid;

    /**
     * 访客状态（10待审批 20预约 30取消预约 40审批拒绝）
     */
    private Integer visitStatus;


    public PersonListRequest(Integer pageNum,Integer pageSize) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public PersonListRequest(String code) {
        this.code = code;
    }

    public PersonListRequest() {
    }
}
