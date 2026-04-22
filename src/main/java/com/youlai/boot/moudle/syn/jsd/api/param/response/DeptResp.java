package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class DeptResp {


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
         * xqmc
         */
        @SerializedName("xqmc")
        private String xqmc;
        /**
         * dkeOpTs
         */
        @SerializedName("dke_op_ts")
        private String dkeOpTs;
        /**
         * dwhid
         */
        @SerializedName("dwhid")
        private String dwhid;
        /**
         * fdwid
         */
        @SerializedName("fdwid")
        private String fdwid;
        /**
         * xqdm
         */
        @SerializedName("xqdm")
        private String xqdm;
        /**
         * dkeOpType
         */
        @SerializedName("dke_op_type")
        private String dkeOpType;
    }
}
