package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class GraduateDeptResp {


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
         * zydm
         */
        @SerializedName("zydm")
        private String zydm;
        /**
         * zyjc
         */
        @SerializedName("zyjc")
        private String zyjc;
        /**
         * zyywmc
         */
        @SerializedName("zyywmc")
        private String zyywmc;
        /**
         * xz
         */
        @SerializedName("xz")
        private String xz;
        /**
         * dwdm
         */
        @SerializedName("dwdm")
        private String dwdm;
        /**
         * dwmc
         */
        @SerializedName("dwmc")
        private String dwmc;
        /**
         * xkmlm
         */
        @SerializedName("xkmlm")
        private String xkmlm;
        /**
         * yjszym
         */
        @SerializedName("yjszym")
        private String yjszym;
        /**
         * zymc
         */
        @SerializedName("zymc")
        private String zymc;
        /**
         * sfsy
         */
        @SerializedName("sfsy")
        private String sfsy;
    }
}
