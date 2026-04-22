package com.youlai.boot.moudle.variable.model.request;

import lombok.Data;

@Data
public class UpdateVariableRequest {

    private Long id;

    private String dateId;

    private String paramCode1;

    private String paramCode2;

    private String paramCode3;
}
