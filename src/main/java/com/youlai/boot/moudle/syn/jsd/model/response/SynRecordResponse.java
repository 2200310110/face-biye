package com.youlai.boot.moudle.syn.jsd.model.response;

import lombok.Data;

@Data
public class SynRecordResponse {

    private Long id;
    private String name;
    private String number;
    private String studentId;
    private String idCard;
    private String mobile;
    private String cardNUmber;
    private String personType;
    private String personState;
    private ChangeDetailResponse changeDetail;
}
