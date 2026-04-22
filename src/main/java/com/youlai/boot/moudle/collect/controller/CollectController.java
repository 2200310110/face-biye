package com.youlai.boot.moudle.collect.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.collect.model.request.CollectListRequest;
import com.youlai.boot.moudle.collect.model.request.DeleteCollectRequest;
import com.youlai.boot.moudle.collect.service.CollectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "采集")
@RestController
@RequestMapping("/api/v1/collect")
public class CollectController {

    @Resource
    private CollectService collectService;

    @PostMapping("/list")
    public Result<Object> list(@RequestBody CollectListRequest request) {
        return Result.success(collectService.page(request));
    }

    @PostMapping("/delete")
    public Result<Object> delete(@RequestBody DeleteCollectRequest request) {
        return Result.success(collectService.delete(request));
    }

    @PostMapping("/statistics")
    public Result<Object> statistics(@RequestBody CollectListRequest request) {
        return Result.success(collectService.statistics(request));
    }
}
