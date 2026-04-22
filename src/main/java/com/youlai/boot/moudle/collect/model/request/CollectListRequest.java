package com.youlai.boot.moudle.collect.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.youlai.boot.common.base.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:17
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CollectListRequest extends BasePageQuery {

    private String name;

    private String number;

    private String username;

    /**
     * 后台上传 1
     * 后台警换 2
     * 人证采集 3
     * 移动上传 4
     * 移动替换 5
     */
    private String collectType;

    private String type;

    private String idCard;

    private String studentId;

    private List<Long> userIdList;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
}
