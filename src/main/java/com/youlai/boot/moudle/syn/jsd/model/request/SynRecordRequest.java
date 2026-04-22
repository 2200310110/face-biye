package com.youlai.boot.moudle.syn.jsd.model.request;

import com.youlai.boot.common.base.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SynRecordRequest extends BasePageQuery {

    private String name;

    private String number;

    private String studentId;

    private String idCard;

    private String mobile;

    private String cardNUmber;

    private String personType;

    private String personState;
}

