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
public class IssueRequest extends BasePageQuery {

    private String nodeId;

    private List<String> nodeIdList;

    private String name;

    private String number;

    private Integer type;

    private List<String> typeList;

    private Integer state;

    private String studentId;

    private String idCard;

    private String issueState;

    private String issueJudgment;

    private String mobile;

    private String issuePerson;

    private String issueFace;

    private String startTime;

    private String endTime;

    private Integer total=1;

    private Integer offset;

    private List<String> codeList;
}
