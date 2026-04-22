package com.youlai.boot.moudle.face.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.face.model.request.*;
import com.youlai.boot.moudle.face.model.response.FaceListResponse;
import com.youlai.boot.moudle.face.model.response.UserResponse;
import com.youlai.boot.moudle.ws.model.BatchVo;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:11
 */
public interface FaceService {

    Page<Face> page(FaceListRequest query);

    List<FaceListResponse> list(FaceListRequest query);

    Object add(AddFaceRequest add);

    Object update(UpdateFaceRequest update);

    Object delete(DeleteFaceRequest delete);

    Object deleteFace(DeleteFaceRequest delete);

    Object updateFace(UpdateFaceRequest update);

    Page<UserResponse> userInfo(UserRequest query);

    Object updatePerson(UpdatePersonRequest update);

    Object detail(UserDetailRequest request);

    List<Face> numbers(List<String> numbers);

    Integer updateFaceByNumber(BatchVo batchVo);

    Object updateFaceV1(String url, Long id);

    Face selectByNumber(String number);

    List<Face> All();

    void handle(List<Face> add, List<Face> update, List<Face> delete);

    List<Face> AllUser();

    Long statistics(List<String> jsdTreeType);

    Long statisticsFace(List<String> jsdTreeType);

    Long statisticsCardNumber(List<String> jsdTreeType);
}
