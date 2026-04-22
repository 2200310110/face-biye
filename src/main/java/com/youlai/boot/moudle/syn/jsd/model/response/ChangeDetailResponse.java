package com.youlai.boot.moudle.syn.jsd.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ChangeDetailResponse {

    private String fieldName;
    private String fieldNameDesc;
    private String oldValue;
    private String newValue;
    private String changeType;
    private String operator;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss" ,timezone = "GMT+8")
    private Date changeTime;
}
