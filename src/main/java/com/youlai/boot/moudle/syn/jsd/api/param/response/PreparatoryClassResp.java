package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class PreparatoryClassResp {

    @SerializedName("Total")
    private Integer total;
    @SerializedName("Rows")
    private List<RowsDTO> rows;

    @NoArgsConstructor
    @Data
    public static class RowsDTO {
        @SerializedName("xznj")
        private String xznj;
        @SerializedName("dke_op_ts")
        private String dkeOpTs;
        @SerializedName("xbdm")
        private String xbdm;
        @SerializedName("zymc")
        private String zymc;
        @SerializedName("dke_op_type")
        private String dkeOpType;
        @SerializedName("yxmc")
        private String yxmc;
        @SerializedName("yxdm")
        private String yxdm;
        @SerializedName("bjmc")
        private String bjmc;
        @SerializedName("zydm")
        private String zydm;
        @SerializedName("zjlxdm")
        private String zjlxdm;
        @SerializedName("wlkh")
        private String wlkh;
        @SerializedName("xm")
        private String xm;
        @SerializedName("xbmc")
        private String xbmc;
        @SerializedName("zjh")
        private String zjh;
        @SerializedName("ykth")
        private String ykth;
        @SerializedName("bjdm")
        private String bjdm;
        @SerializedName("type")
        private String type;

    }
}
