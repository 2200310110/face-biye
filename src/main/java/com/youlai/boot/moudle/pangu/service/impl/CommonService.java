package com.youlai.boot.moudle.pangu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.youlai.boot.moudle.pangu.mapper.PersonInfoMapper;
import com.youlai.boot.moudle.pangu.model.entity.PersonInfo;
import com.youlai.boot.moudle.pangu.model.request.person.PersonDetailRequest;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommonService {

    @Resource
    private PersonInfoMapper personInfoMapper;

    public PersonDetailRequest personDetail(String number) {
        if (number == null || number.trim().isEmpty()) {
            throw new IllegalArgumentException("参数number不能为空");
        }
        List<PersonInfo> personInfos = personInfoMapper.selectList(new QueryWrapper<PersonInfo>()
                .lambda()
                .eq(PersonInfo::getNumber, number));
        if (personInfos == null || personInfos.isEmpty()) {
            throw new RuntimeException("未找到对应的人员信息");
        }
        PersonDetailRequest personDetailRequest = new PersonDetailRequest();
        personDetailRequest.setUuid(personInfos.get(0).getUuid());
        return personDetailRequest;
    }

}
