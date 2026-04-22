package com.youlai.boot.moudle.pangu.model.head;

import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class InitHead {

    private static final String key = "appkey1";
    private  static final String secret = "sdfajk3242324fa!djq7";

    public static Map<String, String> authHead(Object requestBody, String path) {
        Map<String, String> map = new HashMap<>();
        String ctimestamp = String.valueOf(System.currentTimeMillis() + 500000);
        String cnonce = (int) ((Math.random() * 9 + 1) * 100000) + "";
        map.put("ctimestamp", ctimestamp);
        map.put("cnonce", cnonce);
        map.put("cappkey", key);
        // 计算签名
        map.put("csign", SignUtlis.sign(ctimestamp, cnonce, requestBody, "", path, "POST", key, secret));
        log.info("map:{}",map);
        return map;
    }
}
