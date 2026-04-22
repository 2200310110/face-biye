package com.youlai.boot.moudle.pangu.model.request.person.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/30 23:22
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class BasePersonRequest {

    private String uuid;

    /**
     * 性别, 0 未知, 1 男, 2 女
     */
    private String sex;

    private String imageUri;

    private String name;

    /**
     * 用户类别, 1 员工 2访客 3 关注人员
     */
    private Integer type;

    private String code;

    private String identifyNum;

    private String cardNum;

    private List<String> groupList;

    private String orgUuid;
}
