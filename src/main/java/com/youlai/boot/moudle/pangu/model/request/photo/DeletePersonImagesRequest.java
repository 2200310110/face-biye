package com.youlai.boot.moudle.pangu.model.request.photo;

import lombok.Data;

import java.util.List;

@Data
public class DeletePersonImagesRequest {

	private List<String> uuidList;
}
