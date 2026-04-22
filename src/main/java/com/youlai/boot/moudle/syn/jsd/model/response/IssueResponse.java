package com.youlai.boot.moudle.syn.jsd.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class IssueResponse {

    private Long id;

    private String avatar;

    private String name;

    private String number;

    private String state;

    private String type;

    private String issueJudgment;

    private String studentId;

    private String idCard;

    private String mobile;

    private String issueState;

    private String issueFace;

    private String remarkFace;

    private String issuePerson;

    private String remarkPerson;

    private String uuid;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
