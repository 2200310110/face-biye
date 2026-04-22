package com.youlai.boot.moudle.syn.jsd.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PersonSynResponse {

    private Long id;

    private String name;

    private String number;

    private String studentId;

    private String idCard;

    private String mobile;

    private String cardNumber;

    private String avatar;

    private String personType;

    private String personState;

    private String nodeName;

    private String sex;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
