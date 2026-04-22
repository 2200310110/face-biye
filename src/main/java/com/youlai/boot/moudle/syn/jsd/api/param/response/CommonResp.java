package com.youlai.boot.moudle.syn.jsd.api.param.response;


import lombok.Data;

@Data
public class CommonResp<T>   {

    private String msg;
    private T data;
    private Integer code;
}
