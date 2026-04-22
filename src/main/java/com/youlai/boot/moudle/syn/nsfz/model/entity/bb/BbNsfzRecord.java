
package com.youlai.boot.moudle.syn.nsfz.model.entity.bb;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@TableName(value = "tb_bb_nsfz_record")
@Getter
@Setter
public class BbNsfzRecord extends BaseEntity {

    private String number;

    private String name;

    private String mobile;

    private String personType;

    /**
     * 1 新增
     * 3 更新
     * 2 删除
     */
    private String issuanceType;

    /**
     * 下发内容 1人脸 2人员信息
     */
    private String distributeContent;

    /**
     * 下发结果
     * 2成功 1失败
     */
    private String result;

    private String remark;
}
