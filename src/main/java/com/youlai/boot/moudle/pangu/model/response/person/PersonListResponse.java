package com.youlai.boot.moudle.pangu.model.response.person;

import lombok.Data;
import java.util.List;

/**
 * 用户列表响应数据
 */
@Data
public class PersonListResponse {

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 分页大小
     */
    private Integer pageSize;

    /**
     * 总数
     */
    private Integer total;

    /**
     * 用户列表
     */
    private List<PersonItem> list;

    /**
     * 用户信息
     */
    @Data
    public static class PersonItem {

        /**
         * 用户UUID
         */
        private String uuid;

        /**
         * 用户名
         */
        private String name;

        /**
         * 用户类别, 1 员工 2访客 3关注人员
         */
        private Integer type;

        /**
         * 性别, 0 未知, 1 男, 2 女
         */
        private Integer sex;

        /**
         * 用户识别照片的url
         */
        private String imageUri;

        /**
         * 头像的uri
         */
        private String profilePhotoUri;

        /**
         * 员工编码,员工非必须,唯一
         */
        private String code;

        /**
         * 身份证号
         */
        private String identifyNum;

        /**
         * 拜访起始时间(时间戳,毫秒), 访客必须 或 员工入职日期
         */
        private String visitStartTime;

        /**
         * 拜访结束时间(时间戳,毫秒), 访客必须 或 员工离职日期
         */
        private String visitEndTime;

        /**
         * 拜访原因, 访客非必须
         */
        private String visitReason;

        /**
         * 受访人的UUID,访客必须
         */
        private String visitedUuid;

        /**
         * 受访人的姓名, 访客必须
         */
        private String visitedName;

        /**
         * 访客类型, 访客必须, 1 普通访客, 2 VIP
         */
        private Integer visitType;

        /**
         * 访客状态, 访客必须, true 有效, false 无效
         */
        private Boolean visitedStatus;

        /**
         * 身份标签列表
         */
        private List<TagItem> tagList;

        /**
         * 邮箱
         */
        private String email;

        /**
         * 手机号
         */
        private String phone;

        /**
         * 卡号,员工非必须, 唯一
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
         * 密码, 员工非必须
         */
        private String password;

        /**
         * 职位, 员工非必须
         */
        private String postion;

        /**
         * 生日(时间戳,毫秒), 员工非必须
         */
        private String birthday;

        /**
         * 唯一标识, 唯一
         */
        private String uniqueIdentify;

        /**
         * 备注
         */
        private String ext;

        /**
         * 人员所属组列表
         */
        private List<GroupItem> groupList;

        /**
         * 访客所属单位, 访客非必须
         */
        private String visitFirm;

        /**
         * 是否有通行记录
         */
        private Boolean isPassRecord;

        /**
         * 是否有考勤记录
         */
        private Boolean isAttendanceRecord;

        /**
         * 组织Uuid
         */
        private String orgUuid;

        /**
         * 组织名称
         */
        private String orgName;

        /**
         * 访客预约状态（10待审批 20预约 30取消预约 40审批拒绝 50过期 60待审批已删除）
         */
        private Integer visitStatus;

        /**
         * 个性签名
         */
        private String autograph;

        /**
         * 人员楼层信息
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
    }

    /**
     * 标签信息
     */
    @Data
    public static class TagItem {

        /**
         * 标签UUID
         */
        private String tagUuid;

        /**
         * 标签名称
         */
        private String tagName;
    }

    /**
     * 组信息
     */
    @Data
    public static class GroupItem {

        /**
         * 组uuid
         */
        private String uuid;

        /**
         * 组名
         */
        private String name;
    }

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
