package com.youlai.boot.moudle.face.model.request;

import com.youlai.boot.common.base.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:17
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FaceListRequest extends BasePageQuery {

    private String nodeId;

    private List<String> nodeIdList;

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
