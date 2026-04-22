package com.youlai.boot.moudle.pangu.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;

public class FileUtil {

	public static String multipartFileToBase64(MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("文件不能为空");
		}

		byte[] fileBytes = file.getBytes();
		return Base64.getEncoder().encodeToString(fileBytes);
	}

	/**
	 * MultipartFile 转 Base64（带数据 URI 格式）
	 * @param file 上传的文件对象
	 * @return data:image/jpeg;base64,xxx 格式的字符串
	 */
	private String multipartFileToBase64WithPrefix(MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("文件不能为空");
		}

		byte[] fileBytes = file.getBytes();
		String base64 = Base64.getEncoder().encodeToString(fileBytes);

		// 获取文件类型
		String contentType = file.getContentType();
		if (contentType == null) {
			contentType = "application/octet-stream";
		}

		// 返回 data URI 格式
		return "data:" + contentType + ";base64," + base64;
	}
}
