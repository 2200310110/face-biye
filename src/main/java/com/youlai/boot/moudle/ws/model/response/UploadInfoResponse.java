package com.youlai.boot.moudle.ws.model.response;

import com.youlai.boot.moudle.ws.model.BatchVo;
import lombok.Data;

import java.util.List;

@Data
public class UploadInfoResponse {

    private Long total;

    private List<BatchVo> list;

    public UploadInfoResponse(Long total, List<BatchVo> list) {
        this.total = total;
        this.list = list;
    }
}
