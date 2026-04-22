package com.youlai.boot.moudle.ws.model.response;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Set;

@Data
public class CheckResponse {

    private String uid;

    private Boolean isOver;

    public CheckResponse(Set<String> key, String isOver) {
        this.uid = new ArrayList<>(key).get(0).split(":")[1];
        this.isOver = StringUtils.isNotBlank(isOver) || "1".equals(isOver);
    }

    public CheckResponse(String uid) {
        this.uid = uid;
        this.isOver = true;
    }
}
