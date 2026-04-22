package com.youlai.boot.moudle.pangu.model.base;

import lombok.Data;

@Data
public class BaseResponse<T> {

    private String msg;
    private T data;
    private Integer code;

}
