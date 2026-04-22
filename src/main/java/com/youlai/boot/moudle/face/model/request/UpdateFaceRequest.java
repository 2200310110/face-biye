package com.youlai.boot.moudle.face.model.request;

import lombok.Data;

/**
* @Author fengyp5@asiainfo.com
* @Date 2025/12/7 18:14
*/
@Data
public class UpdateFaceRequest {

    private Long id;

    private Long nodeId;

    private String name;

    private String number;

    private String avatar;

    private Integer type;

    private String studentId;

    private String idCard;

    private String mobile;
}
