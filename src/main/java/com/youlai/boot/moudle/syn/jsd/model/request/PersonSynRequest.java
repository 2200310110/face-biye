package com.youlai.boot.moudle.syn.jsd.model.request;

import com.youlai.boot.common.base.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class PersonSynRequest extends BasePageQuery {

    private String name;

    private String number;

    private String studentId;

    private String idCard;

    private String mobile;

    private String cardNumber;

    private String personType;

    private String isDeleted;

    private String personState;

    private String startTime;

    private String endTime;

    private String nodeId;

    private List<String> nodeIdList;

    private String exportType;

    private String uid;
}
