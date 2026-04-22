package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.Data;

@Data
public class CountResponse {

    /**
     * 人员总数
     */
    private Integer personTotalNum;

    /**
     * 人脸数量
     */
    private Integer personFaceNum;

    /**
     * 左掌纹数量
     */
    private Integer palmLeftNum;

    /**
     * 右掌纹数量
     */
    private Integer palmRightNum;

    /**
     * 发卡数量
     */
    private Integer cardNum;
}
