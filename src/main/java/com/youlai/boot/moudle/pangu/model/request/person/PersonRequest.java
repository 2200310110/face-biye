package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.File;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PersonRequest {
    private String uuid;

    private String name;

    private Integer type;

    private Integer sex;

    private String imageUri;

    private String code;

    private String identifyNum;

    private String visitStartTime;

    private String visitEndTime;

    //拜访原因, 访客非必须
    private String visitReason;

    //受访人的UUID,访客必须
    private String visitedUuid;

    //受访人的姓名, 访客必须
    private String visitedName;

    //访客类型, 访客必须, 1 普通访客, 2 VIP
    private Integer visitType;

    private String email;

    private String phone;

    private String cardNum;

    private Boolean isAttendanceRecord;

    private List<String> groupList;
    //当上传失败的时候返回消息
    private String msg;

    private File avatar;

    private String uniqueIdentify;

    private String url;

    private String reason;

    private String orgUuid;
}

