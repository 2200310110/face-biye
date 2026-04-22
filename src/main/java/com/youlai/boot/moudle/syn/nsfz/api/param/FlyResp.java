package com.youlai.boot.moudle.syn.nsfz.api.param;

import lombok.Data;
import lombok.ToString;

@ToString
@Data
public class FlyResp<T> {
    private String code;
    private String msg;
    private T data;
}
