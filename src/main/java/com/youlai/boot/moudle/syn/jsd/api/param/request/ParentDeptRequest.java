package com.youlai.boot.moudle.syn.jsd.api.param.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class ParentDeptRequest {


    /**
     * page
     */
    @SerializedName("page")
    private Integer page;
    /**
     * pagesize
     */
    @SerializedName("pagesize")
    private Integer pagesize;
    /**
     * order
     */
    @SerializedName("order")
    private OrderDTO order;
    /**
     * params
     */
    @SerializedName("params")
    private ParamsDTO params;

    /**
     * OrderDTO
     */
    @NoArgsConstructor
    @Data
    public static class OrderDTO {

        private String bgsj;
    }

    /**
     * ParamsDTO
     */
    @NoArgsConstructor
    @Data
    public static class ParamsDTO {
        /**
         * field
         */
        @SerializedName("dwhid")
        private List<FieldDTO> dwhid;

        /**
         * FieldDTO
         */
        @NoArgsConstructor
        @Data
        public static class FieldDTO {
            /**
             * relation
             */
            @SerializedName("relation")
            private String relation;
            /**
             * logic
             */
            @SerializedName("logic")
            private String logic;
            /**
             * value
             */
            @SerializedName("value")
            private String value;
            /**
             * format
             */
            @SerializedName("format")
            private String format;
            /**
             * resetField
             */
            @SerializedName("resetField")
            private String resetField;
        }
    }
}
