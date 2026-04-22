package com.youlai.boot.moudle.forward.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.forward.service.impl.ForwardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "转发")
@RestController
@RequestMapping("/api/v1/forward")
public class ForwardController {

    @Resource
    private ForwardService forwardService;

    @PostMapping("")
    public Object forward(@RequestBody Map<String, Object> requestData, HttpServletRequest request) {
         return Result.success(forwardService.forward(requestData, request));
    }

}
