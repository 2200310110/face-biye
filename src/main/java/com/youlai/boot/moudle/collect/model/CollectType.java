package com.youlai.boot.moudle.collect.model;

public enum CollectType {

    /**
     * 后台上传
     */
    BACKEND_UPLOAD("1", "后台上传"),

    /**
     * 后台警换
     */
    BACKEND_REPLACE("2", "后台替换"),

    /**
     * 人证采集
     */
    CERTIFICATE_COLLECTION("3", "人证采集"),

    /**
     * 移动上传
     */
    MOBILE_UPLOAD("4", "移动上传"),

    /**
     * 移动替换
     */
    MOBILE_REPLACE("5", "移动替换");

    private final String code;
    private final String description;

    CollectType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static String fromCode(String code) {
        for (CollectType type : CollectType.values()) {
            if (type.code.equals(code)) {
                return type.description;
            }
        }
        return null;
    }
}

