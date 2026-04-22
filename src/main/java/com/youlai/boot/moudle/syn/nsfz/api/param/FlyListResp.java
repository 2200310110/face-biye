package com.youlai.boot.moudle.syn.nsfz.api.param;

import lombok.Data;
import lombok.ToString;

import java.util.List;

@ToString
@Data
public class FlyListResp<T> {
    private String code;
    private String message;
    private List<T> data;
}
