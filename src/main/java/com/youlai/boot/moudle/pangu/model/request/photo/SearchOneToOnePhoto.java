package com.youlai.boot.moudle.pangu.model.request.photo;

import lombok.Data;

@Data
public class SearchOneToOnePhoto {

    private String image1;

    private String image2;

    /**
     * 类型：1 gps地址，2 Base64编码 默认1
     */
    private String imageType;

    public SearchOneToOnePhoto(String image1, String image2) {
        this.image1 = image1;
        this.image2 = image2;
        this.imageType = "2";
    }
}
