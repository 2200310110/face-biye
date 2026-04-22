package com.youlai.boot.moudle.tree.model.response;

import lombok.Data;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/12/7 17:58
 */
@Data
public class TreeResponse {

    private String id;

    private String name;

    private String type;

    private Integer deep;

    private String parentId;

    private String issue1;

    private String issue2;

    private String issue3;

    private List<TreeResponse> children;
}
