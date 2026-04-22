package com.youlai.boot.moudle.face.model.request;

import com.youlai.boot.common.base.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:17
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserRequest extends BasePageQuery {

    private Long nodeId;

    private String name;

    private String number;

    private Integer type;

    private Integer state;

    private String studentId;

    private String idCard;

    private String mobile;

    private String startTime;

    private String endTime;
}
