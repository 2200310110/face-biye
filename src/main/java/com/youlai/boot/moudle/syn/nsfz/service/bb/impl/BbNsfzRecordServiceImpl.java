package com.youlai.boot.moudle.syn.nsfz.service.bb.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.face.model.request.RecordRequest;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.entity.PersonInfo;
import com.youlai.boot.moudle.pangu.model.request.person.UpdatePerson;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.AddPersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.syn.jsd.model.PersonType;
import com.youlai.boot.moudle.syn.nsfz.mapper.bb.BbNsfzRecordMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.bb.BbNsfzRecord;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.bb.BbNsfzRecordService;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BbNsfzRecordServiceImpl extends ServiceImpl<BbNsfzRecordMapper, BbNsfzRecord> implements BbNsfzRecordService {

    @Resource
    private BbNsfzRecordMapper bbNsfzRecordMapper;

    @Resource
    private VariableService variableService;

    @Override
    public Object page(RecordRequest request) {
        Page<BbNsfzRecord> recordPage = bbNsfzRecordMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()),
                new QueryWrapper<BbNsfzRecord>()
                        .lambda()
                        .like(StringUtils.isNotBlank(request.getNumber()), BbNsfzRecord::getNumber, request.getNumber())
                        .like(StringUtils.isNotBlank(request.getPersonType()), BbNsfzRecord::getPersonType, request.getPersonType())
                        .like(StringUtils.isNotBlank(request.getDistributeContent()), BbNsfzRecord::getDistributeContent, request.getDistributeContent())
                        .like(StringUtils.isNotBlank(request.getIssuanceType()), BbNsfzRecord::getIssuanceType, request.getIssuanceType())
                        .between(request.getStartTime()!=null && request.getEndTime() != null, BbNsfzRecord::getCreateTime, request.getStartTime(), request.getEndTime())
                        .like(StringUtils.isNotBlank(request.getResult()), BbNsfzRecord::getResult, request.getResult())
                .orderByDesc(BbNsfzRecord::getCreateTime)
        );
        List<Variable> issuanceTypeList = variableService.findByDataId("issuanceType");
        List<Variable> distributeContent = variableService.findByDataId("distributeContent");
        List<Variable> result = variableService.findByDataId("result");

        Map<String, String> issuanceTypeMap = issuanceTypeList.stream()
                .collect(Collectors.toMap(Variable::getCode, Variable::getName, (existing, replacement) -> existing));

        Map<String, String> distributeContentMap = distributeContent.stream()
                .collect(Collectors.toMap(Variable::getCode, Variable::getName, (existing, replacement) -> existing));

        Map<String, String> resultMap = result.stream()
                .collect(Collectors.toMap(Variable::getCode, Variable::getName, (existing, replacement) -> existing));

        for (BbNsfzRecord jsdRecord : recordPage.getRecords()) {
            String issuanceTypeCode = jsdRecord.getIssuanceType();
            if (issuanceTypeCode != null && issuanceTypeMap.containsKey(issuanceTypeCode)) {
                jsdRecord.setIssuanceType(issuanceTypeMap.get(issuanceTypeCode));
            }


            String distributeContentCode = jsdRecord.getDistributeContent();
            if (distributeContentCode != null && distributeContentMap.containsKey(distributeContentCode)) {
                jsdRecord.setDistributeContent(distributeContentMap.get(distributeContentCode));
            }

            String resultCode = jsdRecord.getResult();
            if (resultCode != null && resultMap.containsKey(distributeContentCode)) {
                jsdRecord.setResult(resultMap.get(resultCode));
            }

            String personTypeCode = jsdRecord.getPersonType();
            jsdRecord.setPersonType(PersonType.fromDescription(personTypeCode));

        }
        return recordPage;
    }

    /**
     * 删除
     * @param batch
     * @param personDetailResponseBaseResponse
     */
    @Override
    public void insertRecord(List<PersonInfo> batch, BaseResponse<DeletePersonResponse> personDetailResponseBaseResponse, List<Face> all) {
        DeletePersonResponse data = personDetailResponseBaseResponse.getData();
        List<DeletePersonResponse.Failures> failures = data.getFailures();
        List<DeletePersonResponse.Successes> successes = data.getSuccesses();

        // 预处理failures和successes为Map，提高查找效率
        Map<String, DeletePersonResponse.Failures> failureMap = failures.stream()
                .collect(Collectors.toMap(DeletePersonResponse.Failures::getUuid, f -> f, (existing, replacement) -> replacement));
        Map<String, DeletePersonResponse.Successes> successMap = successes.stream()
                .collect(Collectors.toMap(DeletePersonResponse.Successes::getUuid, f -> f, (existing, replacement) -> replacement));

        for (PersonInfo personInfo : batch) {
            BbNsfzRecord jsdRecord = new BbNsfzRecord();
            jsdRecord.setNumber(personInfo.getNumber());

            Face face = all.stream().filter(f -> f.getNumber().equals(personInfo.getNumber())).findFirst().orElse(null);
            if (face != null) {
                jsdRecord.setName(face.getName());
                jsdRecord.setMobile(face.getMobile());
                jsdRecord.setPersonType(face.getType());
            } else {
                // 如果face为null，设置默认值或抛出异常，根据业务需求决定
                jsdRecord.setName(null);
                jsdRecord.setMobile(null);
                jsdRecord.setPersonType(null);
            }

            jsdRecord.setIssuanceType("2");

            if (failureMap.containsKey(personInfo.getUuid())) {
                jsdRecord.setResult("1");
            } else if (successMap.containsKey(personInfo.getUuid())) {
                jsdRecord.setResult("2");
            }

            bbNsfzRecordMapper.insert(jsdRecord);
        }
    }

    @Override
    public void insertRecordV1(NsfzPerson face, int i, BaseResponse<Object> objectBaseResponse) {
        BbNsfzRecord jsdRecord = new BbNsfzRecord();
        jsdRecord.setNumber(face.getNumber());
        jsdRecord.setName(face.getName());
        jsdRecord.setMobile(face.getMobile());
        jsdRecord.setPersonType(face.getPersonType());
        jsdRecord.setIssuanceType("3");
        if (i==1){
            jsdRecord.setDistributeContent("1");

        }else if (i==2){
            jsdRecord.setDistributeContent("2");
        }
        if (objectBaseResponse.getCode()!=0){
            jsdRecord.setResult("1");
        }else {
            jsdRecord.setResult("2");
        }
        jsdRecord.setRemark(objectBaseResponse.getMsg());
        bbNsfzRecordMapper.insert(jsdRecord);
    }

    @Override
    public void insertRecordV2(NsfzPerson face, int i, BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse) {
        BbNsfzRecord jsdRecord = new BbNsfzRecord();
        jsdRecord.setNumber(face.getNumber());
        jsdRecord.setName(face.getName());
        jsdRecord.setMobile(face.getMobile());
        jsdRecord.setPersonType(face.getPersonType());
        jsdRecord.setIssuanceType("3");
        if (i==1){
            jsdRecord.setDistributeContent("1");

        }else if (i==2){
            jsdRecord.setDistributeContent("2");
        }
        if (fileUploadResponseBaseResponse.getCode()!=0){
            jsdRecord.setResult("1");
        }else {
            jsdRecord.setResult("2");
        }
        jsdRecord.setRemark(fileUploadResponseBaseResponse.getMsg());
        bbNsfzRecordMapper.insert(jsdRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertJsd(BaseResponse<AddPersonResponse> addPersonResponseBaseResponse) {
        List<BbNsfzRecord> list=new ArrayList<>();
        List<AddPersonResponse.Failures> failures = addPersonResponseBaseResponse.getData().getFailures();
        for (AddPersonResponse.Failures failure : failures) {
            BbNsfzRecord jsdRecord = new BbNsfzRecord();
            jsdRecord.setNumber(failure.getStaffCode());
            jsdRecord.setName(failure.getName());
            jsdRecord.setPersonType(String.valueOf(failure.getType()));
            jsdRecord.setIssuanceType("1");
            jsdRecord.setDistributeContent("2");
            jsdRecord.setResult("1");
            jsdRecord.setRemark(failure.getMsg());
            list.add(jsdRecord);
        }
        List<AddPersonResponse.Successes> successesLists = addPersonResponseBaseResponse.getData().getSuccesses();
        for (AddPersonResponse.Successes  successes : successesLists) {
            BbNsfzRecord jsdRecord = new BbNsfzRecord();
            jsdRecord.setNumber(successes.getStaffCode());
            jsdRecord.setName(successes.getName());
            jsdRecord.setPersonType(String.valueOf(successes.getType()));
            jsdRecord.setIssuanceType("1");
            jsdRecord.setDistributeContent("2");
            jsdRecord.setResult("2");
            jsdRecord.setRemark(successes.getMsg());
            list.add(jsdRecord);
        }
        saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJsd(BaseResponse<Object> voidBaseResponse,UpdatePerson updatePerson) {
        BbNsfzRecord jsdRecord = new BbNsfzRecord();
        jsdRecord.setNumber(updatePerson.getCode());
        jsdRecord.setName(updatePerson.getName());
        jsdRecord.setIssuanceType("3");
        jsdRecord.setDistributeContent("2");
        if (voidBaseResponse.getCode()!=0){
            jsdRecord.setResult("1");
            jsdRecord.setRemark(voidBaseResponse.getMsg());
        }else {
            jsdRecord.setResult("2");
            jsdRecord.setRemark(voidBaseResponse.getMsg());
        }
        save(jsdRecord);
    }

    @Override
    public void deleteJsd(BaseResponse<DeletePersonResponse> deletePersonResponseBaseResponse) {
        deletePersonResponseBaseResponse.getData().getSuccesses().forEach(successes -> {
            BbNsfzRecord jsdRecord = new BbNsfzRecord();
            jsdRecord.setNumber(successes.getCode());
            jsdRecord.setIssuanceType("2");
            jsdRecord.setDistributeContent("2");
            jsdRecord.setResult("2");
            jsdRecord.setRemark(successes.getMsg());
            save(jsdRecord);
        });
        deletePersonResponseBaseResponse.getData().getFailures().forEach(failures -> {
            BbNsfzRecord jsdRecord = new BbNsfzRecord();
            jsdRecord.setNumber(failures.getCode());
            jsdRecord.setIssuanceType("2");
            jsdRecord.setDistributeContent("2");
            jsdRecord.setResult("1");
            jsdRecord.setRemark(failures.getMsg());
            save(jsdRecord);
        });
    }

    @Override
    public Map<String, Map<Integer, Integer>> statisticsByBoth() {
        List<Map<String, Object>> result = bbNsfzRecordMapper.selectMaps(
                new QueryWrapper<BbNsfzRecord>()
                        .select("CAST(issuance_type AS SIGNED) as issuance_key, " +
                                "CAST(distribute_content AS SIGNED) as distribute_key, " +
                                "COUNT(*) as count")
                        .groupBy("issuance_type, distribute_content")
        );

        return result.stream()
                .collect(Collectors.groupingBy(
                        map -> map.get("issuance_key").toString(),
                        Collectors.toMap(
                                map -> Integer.valueOf(map.get("distribute_key").toString()),
                                map -> Integer.valueOf(map.get("count").toString())
                        )
                ));
    }

}
