package com.youlai.boot.moudle.syn.nsfz.model.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 头像打包进度消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvatarProgressMessage {

	/**
	 * 消息类型
	 */
	private String type;

	/**
	 * 当前处理人数
	 */
	private Integer currentCount;

	/**
	 * 总人数
	 */
	private Integer totalCount;

	/**
	 * 成功数量
	 */
	private Integer successCount;

	/**
	 * 失败数量
	 */
	private Integer failCount;

	/**
	 * 进度百分比 (0-100)
	 */
	private Double progress;

	/**
	 * 当前处理的人员编号
	 */
	private String currentNumber;

	/**
	 * 当前处理状态：PROCESSING(处理中), SUCCESS(成功), FAIL(失败), COMPLETE(完成)
	 */
	private String status;

	/**
	 * 消息内容
	 */
	private String message;

	private String url;
}
