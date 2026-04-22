package com.youlai.boot.moudle.forward.model.response;

import lombok.Data;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/12/7 17:58
 */
@Data
public class TreeResponse {

    private Long id;

    private String name;

    private Integer type;

    private Integer deep;

    private Long parentId;

    private List<TreeResponse> children;
}
