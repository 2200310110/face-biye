package com.youlai.boot.moudle.collect.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CollectResponse {

	private Long id;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	private String avatar;

	private Long userId;

	private String name;

	private String number;

	private String type;

	/**
	 * 后台上传 1
	 * 后台警换 2
	 * 人证采集 3
	 * 移动上传 4
	 * 移动替换 5
	 */
	private String collectType;

	private String studentId;

	private String idCard;

	private String mobile;

	private String userName;
}
