package com.youlai.boot.moudle.face.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/12/7 21:44
 */
@Data
public class UserResponse {

    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    private String tree;

    private Long nodeId;

    private String avatar;

    private String name;

    private String number;

    private Integer type;

    private String studentId;

    private String idCard;

    private String mobile;
}
