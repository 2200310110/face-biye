package com.youlai.boot.moudle.face.model.response;

import lombok.Data;

@Data
public class StatisticsResponse {

    private Long count;

    private String desc;

    public StatisticsResponse(Long count, String desc) {
        this.count = count;
        this.desc = desc;
    }
}
