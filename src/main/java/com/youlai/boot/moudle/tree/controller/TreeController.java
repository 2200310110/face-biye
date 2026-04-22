package com.youlai.boot.moudle.tree.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.tree.model.request.TreeRequest;
import com.youlai.boot.moudle.tree.service.impl.TreeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:10
 */
@Tag(name = "组织书")
@RestController
@RequestMapping("/api/v1/tree")
public class TreeController {

    @Resource
    private TreeService treeService;

    @PostMapping("/list")
    public Result<Object> list(@RequestBody TreeRequest request) {
        return Result.success(treeService.list(request));
    }
}
