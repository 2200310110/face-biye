package com.youlai.boot.moudle.syn.jsd.api.param.response;


import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class GraduateResp {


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
         * zydm
         */
        @SerializedName("zydm")
        private String zydm;
        /**
         * sfzx
         */
        @SerializedName("sfzx")
        private String sfzx;
        /**
         * xm
         */
        @SerializedName("xm")
        private String xm;
        /**
         * dkeOpTs
         */
        @SerializedName("dke_op_ts")
        private String dkeOpTs;
        /**
         * xbmc
         */
        @SerializedName("xbmc")
        private String xbmc;
        /**
         * xbdm
         */
        @SerializedName("xbdm")
        private String xbdm;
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
        /**
         * ykth
         */
        @SerializedName("ykth")
        private String ykth;

        @SerializedName("wlkh")
        private String wlkh;
        @SerializedName("type")
        private String type;

        /**
         * zymc
         */
        @SerializedName("zymc")
        private String zymc;
    }
}
