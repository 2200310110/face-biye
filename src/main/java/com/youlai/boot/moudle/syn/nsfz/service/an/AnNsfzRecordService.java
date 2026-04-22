package com.youlai.boot.moudle.syn.nsfz.service.an;

import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.face.model.request.RecordRequest;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.entity.PersonInfo;
import com.youlai.boot.moudle.pangu.model.request.person.UpdatePerson;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.AddPersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.syn.nsfz.model.entity.an.AnNsfzPerson;

import java.util.List;
import java.util.Map;

public interface AnNsfzRecordService {

    Object page(RecordRequest request);

    void insertRecord(List<PersonInfo> batch, BaseResponse<DeletePersonResponse> personDetailResponseBaseResponse,List<Face> all);

    void insertRecordV1(AnNsfzPerson face, int i, BaseResponse<Object> objectBaseResponse);

    void insertJsd(BaseResponse<AddPersonResponse> addPersonResponseBaseResponse);

    void updateJsd(BaseResponse<Object> voidBaseResponse,UpdatePerson updatePerson);

    void deleteJsd(BaseResponse<DeletePersonResponse> deletePersonResponseBaseResponse);

    Map<String, Map<Integer, Integer>> statisticsByBoth();

    void insertRecordV2(AnNsfzPerson face, int i, BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse);
}
