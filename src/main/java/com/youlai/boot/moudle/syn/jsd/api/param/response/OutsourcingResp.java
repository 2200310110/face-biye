package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class OutsourcingResp {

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
         * gh
         */
        @SerializedName("gh")
        private String gh;
        /**
         * dwdm
         */
        @SerializedName("dwdm")
        private String dwdm;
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
         * dwmc
         */
        @SerializedName("dwmc")
        private String dwmc;
        /**
         * xbmc
         */
        @SerializedName("xbmc")
        private String xbmc;
        /**
         * zgh
         */
        @SerializedName("zgh")
        private String zgh;
        /**
         * zbzt
         */
        @SerializedName("zbzt")
        private String zbzt;
        /**
         * xbdm
         */
        @SerializedName("xbdm")
        private String xbdm;
        /**
         * szdw
         */
        @SerializedName("szdw")
        private String szdw;

        @SerializedName("wlkh")
        private String wlkh;
        @SerializedName("type")
        private String type;
        /**
         * ryztmc
         */
        @SerializedName("ryztmc")
        private String ryztmc;
    }
}
