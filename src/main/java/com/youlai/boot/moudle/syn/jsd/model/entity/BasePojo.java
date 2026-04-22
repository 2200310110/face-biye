package com.youlai.boot.moudle.syn.jsd.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serializable;
import java.util.Date;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BasePojo implements Serializable {

    /**
     * id
     */
    @TableId("id")
    private Long id;

    /**
     * 创建时间
     */
    @TableField("create_date")
    private Date createDate;

    /**
     * 操作时间
     */
    @TableField("modify_date")
    private Date modifyDate;

    public void setDates() {
        this.createDate = new Date();
        this.modifyDate = new Date();
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }


    public Date getModifyDate() {
        return modifyDate;
    }


    public void setModifyDate(Date modifyDate) {
        this.modifyDate = modifyDate;
    }

    @Override
    public String toString() {
        return "BasePojo{" +
                "id=" + id +
                ", createDate=" + createDate +
                ", modifyDate=" + modifyDate +
                '}';
    }

}
