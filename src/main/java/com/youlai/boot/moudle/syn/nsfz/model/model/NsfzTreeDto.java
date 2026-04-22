package com.youlai.boot.moudle.syn.nsfz.model.model;

import lombok.Data;

@Data
public class NsfzTreeDto {

    private String uid;

    private String issue1;

    private String issue2;

    private String issue3;

    public NsfzTreeDto(String uid, String issue1, String issue2, String issue3) {
        this.issue1 = issue1;
        this.issue2 = issue2;
        this.issue3 = issue3;
        this.uid = uid;
    }

    public void setIssue(String uid ,String issue1, String issue2, String issue3) {
        this.issue1 = issue1;
        this.issue2 = issue2;
        this.issue3 = issue3;
        this.uid = uid;
    }
}
