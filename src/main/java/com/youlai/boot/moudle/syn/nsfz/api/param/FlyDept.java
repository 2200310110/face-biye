package com.youlai.boot.moudle.syn.nsfz.api.param;

import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@ToString
@Data
public class FlyDept {
    private String departmentName;
    private String parentDepartmentId;

    private String departmentCode;

    private String typeCode;

    private Date createTime;

    private String parentOrgId;

    /**
     * 部门id
     */
    private String id;

    /**
     * 子部门集合
     */
    private List<FlyDept> subDepartments;
}
