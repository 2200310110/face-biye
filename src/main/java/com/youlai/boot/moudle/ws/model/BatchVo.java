package com.youlai.boot.moudle.ws.model;

import com.youlai.boot.moudle.ws.model.euem.State;
import lombok.Data;

import java.io.File;

@Data
public class BatchVo {

    private Integer batch;

    private Long id;

    private String number;

    /**
     * 1待检验
     * 2检查中
     * 3检查通过
     * 4检查失败
     */
    private String state;

    private String type;

    private String url;

    private String fileName;

    private String ruler;

    private String studentId;

    private String idCard;

    private String name;

    private String mobile;

    public BatchVo(String number, String url, Integer batch ,String storagePath,String fileName) {
        this.number = number;
        this.url = url.replace(storagePath, "imgs/");
        this.batch = batch;
        this.state = State.getByCode(1);
        this.fileName = getFileName(fileName);
        this.ruler = "人员编号";
    }

    public BatchVo() {

    }

    private String getFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        int lastSeparatorIndex = filePath.lastIndexOf(File.separator);
        String fileNameWithExtension;
        if (lastSeparatorIndex != -1) {
            fileNameWithExtension = filePath.substring(lastSeparatorIndex + 1);
        } else {
            fileNameWithExtension = filePath;
        }
        return fileNameWithExtension;
    }
}
