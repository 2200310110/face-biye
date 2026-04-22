package com.youlai.boot.moudle.syn.nsfz.model.model;

import lombok.Data;
@Data
public class IdIssue1DTO {
	private String id;
	private String issue1;

	public IdIssue1DTO(String id, String issue1) {
		this.id = id;
		this.issue1 = issue1;
	}
}


