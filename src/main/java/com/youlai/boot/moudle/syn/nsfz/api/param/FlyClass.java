package com.youlai.boot.moudle.syn.nsfz.api.param;

import lombok.Data;

import java.util.Date;

@Data
public class FlyClass {
    /**
     * 学校id
     */
    private String id;

    private Date classOpenTime;

    private String classShortId;

    private String className;

    private String graduatedYear;

    private String aliasName;

    private String inYear;

    private String gradeCode;

    private String phaseCode;

    private String labelName;

    private String campusId;

}
