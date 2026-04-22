package com.youlai.boot.moudle.pangu.model.response.file;

import lombok.Data;

@Data
public class FileUploadResponse {
    private Integer code;
    private String msg;
    private String uri;
}
