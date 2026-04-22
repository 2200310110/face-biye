package com.youlai.boot.moudle.collect.model.request;

import lombok.Data;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:29
 */
@Data
public class DeleteCollectRequest {

    private List<Long> ids;
}
