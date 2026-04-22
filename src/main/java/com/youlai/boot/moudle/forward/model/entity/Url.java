package com.youlai.boot.moudle.forward.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:30
 */
@TableName(value = "tb_url")
@Getter
@Setter
public class Url extends BaseEntity {

    private String url;

    private Integer type;

    private Integer system;

    private String remark;
}
