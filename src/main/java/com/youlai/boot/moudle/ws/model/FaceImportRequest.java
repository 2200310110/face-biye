package com.youlai.boot.moudle.ws.model;

import com.youlai.boot.moudle.ws.model.euem.State;
import lombok.Data;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/12/7 22:37
 */
@Data
public class FaceImportRequest {

    private Integer batch;

    private Integer picCont;

    private Integer uploadSum;

    private Integer uploadCount;

    private Integer passCount;

    private String ruler;

    /**
     * 1待检验
     * 2检查中
     * 3检查通过
     * 4检查失败
     */
    private String state;

    private String reason;

    private List<Type> types;

    @Data
    public static class Type{

        private String type;

        private Integer count;
    }

    public FaceImportRequest(Integer batch, Integer uploadSum, Integer uploadCount, Integer passCount, List<Type> types,
                             String state ,String reason ,Integer picCont) {
        this.batch = batch;
        this.uploadSum = uploadSum;
        this.uploadCount = uploadCount;
        this.passCount = passCount;
        this.types = types;
        this.state = state;
        this.picCont = picCont;
        this.reason = reason;
        this.ruler = "人员编号";
    }
}
