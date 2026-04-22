package com.youlai.boot.moudle.ws.model.request;

import com.youlai.boot.common.base.BasePageQuery;
import lombok.Data;

@Data
public class UploadInfoRequest extends BasePageQuery {

    private String uid;

    private String name;

    private String number;

    private String studentId;

    private String idCard;

    private String batch;

    private String fileName;

    private String state;

    private String type;
}
