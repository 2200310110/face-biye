package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.Data;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/30 22:48
 */
@Data
public class DeletePersonRequest {

    private List<String> uuidList;

    public DeletePersonRequest(List<String> uuidList) {
        this.uuidList = uuidList;
    }

    public DeletePersonRequest() {
    }
}
