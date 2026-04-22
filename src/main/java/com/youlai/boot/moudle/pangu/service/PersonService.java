package com.youlai.boot.moudle.pangu.service;

import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.request.person.*;
import com.youlai.boot.moudle.pangu.model.request.person.base.BasePersonRequest;
import com.youlai.boot.moudle.pangu.model.request.photo.DeletePersonImagesRequest;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.AddPersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonDetailResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonListResponse;
import com.youlai.boot.moudle.pangu.model.response.photo.DeletePersonImagesResponse;
import com.youlai.boot.moudle.pangu.model.response.photo.SearchOneToOnePhotoResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface PersonService {

    BaseResponse<FileUploadResponse> faceQuality(MultipartFile file, File file1) throws IOException;

    BaseResponse<FileUploadResponse> faceToFace(MultipartFile file, MultipartFile file1) throws IOException;

    BaseResponse<SearchOneToOnePhotoResponse> searchOneToOnePhoto(String s, String s1);

    BaseResponse<AddPersonResponse> addPerson(List<PersonRequest> basePersonRequests);

    BaseResponse<PersonListResponse> personList(PersonListRequest basePersonRequests);

    BaseResponse<Object> updatePerson(UpdatePerson request);

    BaseResponse<PersonDetailResponse> detail(PersonDetailRequest request);

    BaseResponse<CountResponse> count(CountRequest request);

    BaseResponse<DeletePersonResponse> deletePerson(DeletePersonRequest request);

    void handle(List<String> allNumber,List<Face> all);

    List<PersonListResponse.PersonItem> personListAll();

    BaseResponse<DeletePersonImagesResponse> deletePersonAvatar(DeletePersonImagesRequest request);
}
