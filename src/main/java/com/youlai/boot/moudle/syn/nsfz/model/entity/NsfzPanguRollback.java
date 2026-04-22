package com.youlai.boot.moudle.syn.nsfz.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 盘古数据修改回滚记录
 */
@Data
@TableName("tb_nsfz_pangu_rollback")
public class NsfzPanguRollback {

	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 人员 UUID
	 */
	private String uuid;

	/**
	 * 原始卡号（修改前）
	 */
	private String originalCode;

	/**
	 * 新卡号（修改后）
	 */
	private String newCode;

	/**
	 * 人员姓名
	 */
	private String name;

	/**
	 * 修改的服务器地址
	 */
	private String serverUrl;

	/**
	 * 是否已回滚 0-否 1-是
	 */
	private Integer isRolledBack;

	/**
	 * 回滚时间
	 */
	private LocalDateTime rollbackTime;

	/**
	 * 创建时间
	 */
	private LocalDateTime createTime;
}

