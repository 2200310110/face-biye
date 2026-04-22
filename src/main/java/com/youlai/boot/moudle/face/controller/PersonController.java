package com.youlai.boot.moudle.face.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.face.model.request.UpdatePersonRequest;
import com.youlai.boot.moudle.face.model.request.UserDetailRequest;
import com.youlai.boot.moudle.face.model.request.UserRequest;
import com.youlai.boot.moudle.face.service.impl.FaceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/12/7 21:41
 */
@Tag(name = "人脸信息")
@RestController
@RequestMapping("/api/v1/user")
public class PersonController {

    @Resource
    private FaceService faceService;

    @PostMapping("/list")
    public Result<Object> list(@RequestBody UserRequest request) {
        return Result.success(faceService.userInfo(request));
    }

    @PostMapping("/update")
    public Result<Object> update(@RequestBody UpdatePersonRequest request) {
        return Result.success(faceService.updatePerson(request));
    }

    @PostMapping("/detail")
    public Result<Object> detail(@RequestBody UserDetailRequest request) {
        return Result.success(faceService.detail(request));
    }
}
