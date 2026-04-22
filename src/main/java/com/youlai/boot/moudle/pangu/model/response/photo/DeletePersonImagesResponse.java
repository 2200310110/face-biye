package com.youlai.boot.moudle.pangu.model.response.photo;


import lombok.Data;

import java.util.List;

@Data
public class DeletePersonImagesResponse {

	private List<FailureItem> failures;
	private List<SuccessItem> successes;

	@Data
	public static class FailureItem {
		// 根据实际失败项的结构定义字段
		private String uuid;
		private String reason;
		// 其他可能的字段...
	}

	@Data
	public static class SuccessItem {
		private String uuid;
	}
}
