package com.youlai.boot.moudle.face.model.request;

import lombok.Data;

@Data
public class CalibrationRequest {

    private String type;
    private String number;

    private Boolean isAll;
}
