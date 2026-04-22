package com.youlai.boot.moudle.pangu.conver;

import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.pangu.model.request.person.base.BasePersonRequest;

import java.util.ArrayList;
import java.util.List;

public class Transformation {

    public static List<BasePersonRequest> transformation(List<Face> faceList){
        List<BasePersonRequest> list = new ArrayList<>();
        for (Face face : faceList) {
            BasePersonRequest basePersonRequest = new BasePersonRequest();
            basePersonRequest.setName(face.getName());
            basePersonRequest.setIdentifyNum(face.getIdCard());
            basePersonRequest.setCode(face.getNumber());
            list.add(basePersonRequest);
        }
        return list;
    }
}
