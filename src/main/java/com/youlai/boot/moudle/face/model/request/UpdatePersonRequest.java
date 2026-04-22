package com.youlai.boot.moudle.face.model.request;

import lombok.Data;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:17
 */
@Data
public class UpdatePersonRequest{

    private Long id;

    private Long nodeId;

    private String idCard;

    private String mobile;
}
