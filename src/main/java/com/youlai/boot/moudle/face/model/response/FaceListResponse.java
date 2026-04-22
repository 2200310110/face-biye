package com.youlai.boot.moudle.face.model.response;

import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:19
 */
@Data
@ColumnWidth(20)
public class FaceListResponse {

    @ExcelProperty(value = "用户名")
    private String username;
}
