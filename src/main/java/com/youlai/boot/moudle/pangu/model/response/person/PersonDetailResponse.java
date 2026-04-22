package com.youlai.boot.moudle.pangu.model.response.person;

import lombok.Data;

import java.util.List;

@Data
public class PersonDetailResponse {
    private String uuid;                    // 用户UUID
    private String name;                    // 用户名
    private Integer type;                   // 用户类别, 1 员工 2访客 3关注人员
    private Integer sex;                    // 性别, 0 未知, 1 男, 2 女
    private String imageUri;                // 用户识别照片的url
    private String code;                    // 员工编码,员工非必须,唯一
    private String identifyNum;             // 身份证号
    private String visitStartTime;          // 拜访起始时间(时间戳,毫秒), 访客必须 或 员工入职时间
    private String visitEndTime;            // 拜访结束时间(时间戳,毫秒), 访客必须 或 员工离职时间
    private String entryTime;               // 入职时间(时间戳, 毫秒), 员工非必须
    private String visitReason;             // 拜访原因, 访客非必须
    private String visitedUuid;             // 受访人的UUID,访客必须
    private String visitedName;             // 受访人的姓名, 访客必须
    private Integer visitType;              // 访客类型, 访客必须, 1 普通访客, 2 VIP
    private Boolean visitedStatus;          // 访客状态, 访客必须, true 有效, false 无效
    private String email;                   // 邮箱
    private String phone;                   // 手机号
    private String cardNum;                 // 卡号,员工非必须, 唯一
    private String cardBegin;               // 卡片生效日期，精确到天，格式为yyyy-MM-dd
    private String cardEnd;                 // 卡片失效日期，精确到天，格式为yyyy-MM-dd
    private String password;                // 密码, 员工非必须
    private String postion;                 // 职位, 员工非必须
    private String birthday;                // 生日(时间戳,毫秒), 员工非必须
    private String uniqueIdentify;          // 唯一标识, 唯一
    private String ext;                     // 备注
    private List<Group> groupList;          // 人员所属组列表
    private List<Tag> tagList;              // 身份
    private String visitFirm;               // 访客所属单位, 访客非必须
    private String orgUuid;                 // 组织Uuid
    private String orgName;                 // 组织名称
    private Integer visitStatus;            // 访客预约状态（10待审批 20预约 30取消预约 40审批拒绝 50过期 60待审批已删除
    private String profilePhotoUri;         // 头像的url
    private String autograph;               // 个性签名
    private PersonFloor personFloor;        // 人员楼层
    private String palmPrintsLeftUri;       // 左掌纹图片uri
    private String palmPrintsRightUri;      // 右掌纹图片uri
    private String palmPrintsLeftIrUri;     // 左掌纹IR uri
    private String palmPrintsRightIrUri;    // 右掌纹IR uri

    @Data
    public static class Group {
        private String uuid;                // 组uuid
        private String name;                // 组名
    }
    // Tag 内部类
    @Data
    public static class Tag {
        private String tagUuid;
        private String tagName;
    }

    // PersonFloor 内部类
    @Data
    public static class PersonFloor {
        private List<Integer> defaultFloors;    // 默认楼层
        private List<Integer> authFloors;       // 权限楼层
    }
}
