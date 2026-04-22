package com.youlai.boot.moudle.face.model.request;

import lombok.Data;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:25
 */
@Data
public class AddFaceRequest {

    private Long nodeId;

    private String name;

    private String avatar;

    private String number;

    private Integer type;

    private String studentId;

    private String idCard;

    private String mobile;
}
