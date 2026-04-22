package com.youlai.boot.moudle.syn.nsfz.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.google.gson.reflect.TypeToken;
import com.iflytek.fsp.shield.java.sdk.model.ApiResponse;
import com.youlai.boot.common.util.OkHttpUtil;
import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.syn.nsfz.api.ShieldSyncApp;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyListResp;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyResp;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyStudent;
import com.youlai.boot.moudle.syn.nsfz.api.param.Role;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.model.model.AppRequest;
import com.youlai.boot.moudle.syn.nsfz.model.model.NsfzPersonBo;
import com.youlai.boot.moudle.syn.nsfz.model.model.NsfzPersonV1Bo;
import com.youlai.boot.moudle.syn.nsfz.model.model.VisitBo;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import com.youlai.boot.platform.file.model.FileInfo;
import com.youlai.boot.platform.file.service.FileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Tag(name = "人脸信息")
@RestController
@RequestMapping("/api/v1/app")
@Slf4j
public class AppController {

	@Resource
	private NsfzPersonService nsfzPersonService;

	@Resource
	private FileService fileService;

	@Value("${oss.local.storage-path}")
	private String storagePath;

	@PostMapping("")
	public Result<Object> app(@RequestBody AppRequest request) {
		log.info("App调用：{}",request.toString());
		ShieldSyncApp shieldSyncApp = new ShieldSyncApp("270ef909dd424c9e915171a3fdad2f1c","d51e24636fada75991397be1d110d4e3",
				"305C300D06092A864886F70D0101010500034B003048024100969C51224E2678E1A0C9BF5753C6E2FCBF674503861F33A7CBE0ABC5F28677B8AD9D1BB5E27C279995CFCC5157A139E6896313D1B42D65469D2B506551C4A9B50203010001",
				"89d18e3dbe30237d523c8fcd3d69d1888ff14c3dea80f52ba02e99ae4d313e163382fb083828955b4ccb247ac77ca9707570c02ba3447a75");
		String appkey = "270ef909dd424c9e915171a3fdad2f1c";
		String appsecret = "d51e24636fada75991397be1d110d4e3";
		String iflyssost = request.getCode();

		String validateUrl = String.format("http://edu.nsfz.net/sso-oauth/validateTicket?appkey=%s&appsecret=%s&iflyssost=%s",
				appkey, appsecret, iflyssost);

		BaseResponse response;
		try {
			response = OkHttpUtil.sendPostJson(validateUrl,
					"",new HashMap<>(),
					null,new TypeToken<BaseResponse>() {}.getType());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		if (response.getCode()!=1){
			throw new RuntimeException(response.getMsg());
		}

		log.info("根据票据获取userId-------");
		final ApiResponse userByUserId = shieldSyncApp.getUserByUserId((String) response.getData());
		FlyResp<FlyStudent> userInfo=shieldSyncApp.parseObject(userByUserId,FlyStudent.class);
		log.info("用户信息:{}",userInfo);
		if (userInfo.getCode()==null || userInfo.getData()==null){
			return Result.failed("用户信息获取失败");
		}


		FlyStudent data = userInfo.getData();

		//查询用户是什么角色,查询到了，用openid和角色名称去查询admin，最终确定一个admin，因为一个微信的openid可能存在登录多个角色的情况
		FlyListResp<Role> objectFlyListResp = shieldSyncApp.parseObjectArray(shieldSyncApp.listRoleByUserId(data.getId()), Role.class);

		log.info("用户角色:{}",objectFlyListResp);
		NsfzPerson userParam = new NsfzPerson();
		for (Role r : objectFlyListResp.getData()) {
			if ("teacher".equals(r.getEnName())) {
				userParam.setIdCard(data.getIdCardNo());
				return Result.success(nsfzPersonService.list(new LambdaQueryWrapper<>(NsfzPerson.class).eq(NsfzPerson::getIdCard,userParam.getIdCard())));
			} else if ("parent".equals(r.getEnName())) {

			}else if ("student".equals(r.getEnName())) {
				FlyResp<String> schoolNoByStudentInSchool = shieldSyncApp.parseObject(shieldSyncApp.getSchoolNoByStudentInSchool(data.getId(), ShieldSyncApp.FLAY_ID), String.class);
				userParam.setNumber(schoolNoByStudentInSchool.getData());
				return Result.success(nsfzPersonService.list(new LambdaQueryWrapper<>(NsfzPerson.class).eq(NsfzPerson::getNumber,userParam.getNumber())));
			}
		}
		return Result.success();
	}

	@PostMapping("/upload")
	public Result<Object> upload(@RequestBody NsfzPersonBo request) {
		try {
			final String avatar = request.getAvatar();

			if (avatar == null || avatar.isEmpty()) {
				throw new IllegalArgumentException("头像 Base64 数据不能为空");
			}
			String[] parts = avatar.split(",");
			String base64Data;
			String format = "png";

			if (parts.length == 2) {
				String prefix = parts[0];
				base64Data = parts[1];
				if (prefix.contains("image/png")) {
					format = "png";
				} else if (prefix.contains("image/jpeg") || prefix.contains("image/jpg")) {
					format = "jpg";
				} else if (prefix.contains("image/gif")) {
					format = "gif";
				}
			} else {
				base64Data = avatar;
			}
			byte[] imageBytes = Base64.getDecoder().decode(base64Data);
			String fileName = UUID.randomUUID().toString() + "." + format;
			MultipartFile multipartFile = new MockMultipartFile(
					fileName,
					fileName,
					"image/" + format,
					imageBytes
			);
			FileInfo fileInfo = fileService.uploadFile(multipartFile);
			log.info("图片上传成功，文件名：{}, URL: {}", fileName, fileInfo.getUrl());
			nsfzPersonService.update(new UpdateWrapper<NsfzPerson>().eq("number",request.getNumber())
					.set("avatar",fileInfo.getUrl().replace(storagePath,"imgs/")));
			return Result.success(fileInfo);
		}catch (Exception e){
			log.error("图片上传失败",e);
			return Result.failed("图片上传失败");
		}
	}

	@PostMapping("/uploadV1")
	public Result<Object> uploadV1(@RequestBody NsfzPersonV1Bo request) {
		try {
			final String avatar = request.getAvatar();

			if (avatar == null || avatar.isEmpty()) {
				throw new IllegalArgumentException("头像 Base64 数据不能为空");
			}
			String[] parts = avatar.split(",");
			String base64Data;
			String format = "png";

			if (parts.length == 2) {
				String prefix = parts[0];
				base64Data = parts[1];
				if (prefix.contains("image/png")) {
					format = "png";
				} else if (prefix.contains("image/jpeg") || prefix.contains("image/jpg")) {
					format = "jpg";
				} else if (prefix.contains("image/gif")) {
					format = "gif";
				}
			} else {
				base64Data = avatar;
			}
			byte[] imageBytes = Base64.getDecoder().decode(base64Data);
			String fileName = UUID.randomUUID().toString() + "." + format;
			MultipartFile multipartFile = new MockMultipartFile(
					fileName,
					fileName,
					"image/" + format,
					imageBytes
			);
			FileInfo fileInfo = fileService.uploadFile(multipartFile);
			log.info("图片上传成功，文件名：{}, URL: {}", fileName, fileInfo.getUrl());
			nsfzPersonService.update(new UpdateWrapper<NsfzPerson>().eq("id_card",request.getIdCard())
					.set("avatar",fileInfo.getUrl().replace(storagePath,"imgs/")));
			return Result.success(fileInfo);
		}catch (Exception e){
			log.error("图片上传失败",e);
			return Result.failed("图片上传失败");
		}
	}

	@PostMapping("/search")
	public Result<Object> upload(@RequestBody VisitBo request) {
		final List<NsfzPerson> list = nsfzPersonService.list(new LambdaQueryWrapper<>(NsfzPerson.class).eq(NsfzPerson::getIdCard, request.getIdCard()));
		if (!list.isEmpty()){
			return Result.success(list);
		}
		return Result.failed("未找到该用户");
	}
}
