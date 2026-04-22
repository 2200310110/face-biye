package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class PersonTypeResp {
    @SerializedName("Total")
    private Integer total;
    @SerializedName("Rows")
    private List<RowsDTO> rows;

    @NoArgsConstructor
    @Data
    public static class RowsDTO {
        @SerializedName("sfzx")
        private String sfzx;
        @SerializedName("wlkh")
        private String wlkh;
        @SerializedName("xm")
        private String xm;
        @SerializedName("xykh")
        private String xykh;
        @SerializedName("type")
        private String type;
    }
}
