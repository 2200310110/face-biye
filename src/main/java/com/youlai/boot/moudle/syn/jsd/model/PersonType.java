package com.youlai.boot.moudle.syn.jsd.model;

import lombok.Getter;

@Getter
public enum PersonType {
    TEACHER("60", "教职工"),
    RETIRED_TEACHER("61", "退休教职工"),
    CONTRACT_STAFF("70", "聘用人员"),
    UNDERGRADUATE_STUDENT("30", "本科生"),
    GRADUATE_STUDENT("20", "研究生"),
    INTERNATIONAL_STUDENT("39", "留学生");

    private final String code;
    private final String description;

    PersonType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static String fromDescription(String code) {
        for (PersonType type : PersonType.values()) {
            if (type.getCode().equals(code)) {
                return type.getDescription();
            }
        }
        return  null;
    }

}
