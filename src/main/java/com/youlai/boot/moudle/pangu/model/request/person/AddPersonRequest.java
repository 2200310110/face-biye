package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/30 22:48
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AddPersonRequest {

    /**
     * 用户列表,单次仅支持批量添加1-200个人员
     */
    private List<PersonRequest> personList;
}
