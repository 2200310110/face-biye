package com.youlai.boot.moudle.syn.jsd.util;

public class HistoryUtil {

    public static String getFieldDescription(String fieldName) {
        return switch (fieldName) {
            case "name" -> "姓名";
            case "number" -> "编号";
            case "personType" -> "人员类型";
            case "sex" -> "性别";
            case "idCard" -> "身份证号";
            case "mobile" -> "手机号";
            case "cardNumber" -> "卡号";
            case "address" -> "地址";
            case "nodeId" -> "节点ID";
            default -> fieldName;
        };
    }
}
