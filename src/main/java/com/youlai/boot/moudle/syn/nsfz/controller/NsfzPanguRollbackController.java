package com.youlai.boot.moudle.syn.nsfz.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.special.SaticScheduleTask;
import com.youlai.boot.moudle.syn.jsd.model.request.PersonSynRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "人脸信息")
@RestController
@RequestMapping("/api/xxx/")
public class NsfzPanguRollbackController {

	@Resource
	private SaticScheduleTask saticScheduleTask;

	@PostMapping("/v1")
	public Result<Object> v1() {
		saticScheduleTask.configureTasks();
		return Result.success();
	}

	@PostMapping("/v2")
	public Result<Object> v2(@RequestBody PersonSynRequest request) {
		return Result.success(saticScheduleTask.rollbackPanguData(null));
	}
}
