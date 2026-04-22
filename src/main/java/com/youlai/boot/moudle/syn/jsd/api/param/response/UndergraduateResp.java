package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class UndergraduateResp {


    /**
     * total
     */
    @SerializedName("Total")
    private Integer total;
    /**
     * rows
     */
    @SerializedName("Rows")
    private List<RowsDTO> rows;

    /**
     * RowsDTO
     */
    @NoArgsConstructor
    @Data
    public static class RowsDTO {
        /**
         * sfzjh
         */
        @SerializedName("sfzjh")
        private String sfzjh;
        /**
         * sfzx
         */
        @SerializedName("sfzx")
        private String sfzx;
        /**
         * dkeOpTs
         */
        @SerializedName("dke_op_ts")
        private String dkeOpTs;
        /**
         * xbdm
         */
        @SerializedName("xbdm")
        private String xbdm;
        /**
         * zymc
         */
        @SerializedName("zymc")
        private String zymc;
        /**
         * dkeOpType
         */
        @SerializedName("dke_op_type")
        private String dkeOpType;
        /**
         * yxmc
         */
        @SerializedName("yxmc")
        private String yxmc;

        @SerializedName("wlkh")
        private String wlkh;
        /**
         * xh
         */
        @SerializedName("xh")
        private String xh;
        /**
         * yxdm
         */
        @SerializedName("yxdm")
        private String yxdm;
        /**
         * bjmc
         */
        @SerializedName("bjmc")
        private String bjmc;
        /**
         * zydm
         */
        @SerializedName("zydm")
        private String zydm;
        /**
         * xm
         */
        @SerializedName("xm")
        private String xm;
        /**
         * xbmc
         */
        @SerializedName("xbmc")
        private String xbmc;
        /**
         * ykth
         */
        @SerializedName("ykth")
        private String ykth;
        /**
         * bjdm
         */
        @SerializedName("bjdm")
        private String bjdm;

        @SerializedName("type")
        private String type;
    }
}
