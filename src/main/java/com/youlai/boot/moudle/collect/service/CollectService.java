package com.youlai.boot.moudle.collect.service;

import com.youlai.boot.moudle.collect.model.request.CollectListRequest;
import com.youlai.boot.moudle.collect.model.request.DeleteCollectRequest;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.ws.model.BatchVo;

public interface CollectService {

    Object page(CollectListRequest request);

    Object delete(DeleteCollectRequest request);

    void insertCollect(BatchVo batchVo);

    Object insertCollectRecord(Face face,String code);

    Object insertCollectRecord(NsfzPerson face, String code);

    Object statistics(CollectListRequest request);
}
