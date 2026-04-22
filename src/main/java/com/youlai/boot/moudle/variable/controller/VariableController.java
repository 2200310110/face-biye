package com.youlai.boot.moudle.variable.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.variable.model.request.UpdateVariableRequest;
import com.youlai.boot.moudle.variable.model.request.VariableRequest;
import com.youlai.boot.moudle.variable.service.VariableService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "常量表")
@RestController
@RequestMapping("/api/v1/variable")
public class VariableController {

    @Resource
    private VariableService variableService;

    @PostMapping("/list")
    public Result<Object> list(@RequestBody VariableRequest request) {
        return Result.success(variableService.list(request));
    }

    @PostMapping("/update")
    public Result<Object> update(@RequestBody UpdateVariableRequest request) {
        return Result.success(variableService.update(request));
    }
}
