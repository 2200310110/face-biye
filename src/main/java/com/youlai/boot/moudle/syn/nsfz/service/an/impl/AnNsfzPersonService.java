package com.youlai.boot.moudle.syn.nsfz.service.an.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.config.IocBeanUtil;
import com.youlai.boot.moudle.face.model.request.IssueRequest;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.request.person.DeletePersonRequest;
import com.youlai.boot.moudle.pangu.model.request.person.PersonRequest;
import com.youlai.boot.moudle.pangu.model.request.person.UpdatePerson;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.AddPersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonListResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.syn.jsd.model.request.DetailRequest;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyStudent;
import com.youlai.boot.moudle.syn.nsfz.mapper.an.AnNsfzPersonMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.an.AnNsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.service.an.AnNsfzRecordService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AnNsfzPersonService extends ServiceImpl<AnNsfzPersonMapper, AnNsfzPerson> {

    @Resource
    private PersonService personService;

    @Resource
    private AnNsfzRecordService anNsfzRecordService;

    @Resource
    private NsfzTreeService nsfzTreeService;


    public Page<AnNsfzPerson> jsdIssue(IssueRequest request) {
        return baseMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<AnNsfzPerson>()
                        .like(StringUtils.isNotBlank(request.getName()),AnNsfzPerson::getName, request.getName())
                        .like(StringUtils.isNotBlank(request.getNumber()),AnNsfzPerson::getNumber, request.getNumber())
                        .like(StringUtils.isNotBlank(request.getStudentId()),AnNsfzPerson::getStudentId, request.getStudentId())
                        .isNull(StringUtils.isNotBlank(request.getIssueFace()) && "4".equals(request.getIssueFace()),AnNsfzPerson::getPangGuAvatar)
                        .isNotNull(StringUtils.isNotBlank(request.getIssueFace()) && "1".equals(request.getIssueFace()),AnNsfzPerson::getPangGuAvatar)
                        .like(request.getState()!=null,AnNsfzPerson::getIsDeleted, request.getState())
                        .and(CollectionUtils.isEmpty(request.getCodeList()), wrapper ->
                                wrapper.isNull(AnNsfzPerson::getPersonType))
                        .in(CollectionUtils.isNotEmpty(request.getCodeList()),AnNsfzPerson::getPersonType, request.getCodeList())
                        .isNotNull(StringUtils.isNotBlank(request.getIssuePerson()) && "1".equals(request.getIssuePerson())
                                ,AnNsfzPerson::getUuid)
                        .isNull(StringUtils.isNotBlank(request.getIssuePerson()) && "4".equals(request.getIssuePerson())
                                ,AnNsfzPerson::getUuid)
                        .between(request.getStartTime()!=null && request.getEndTime()!=null,AnNsfzPerson::getUpdateTime,request.getStartTime(),request.getEndTime())
                        .in(CollectionUtils.isNotEmpty(request.getNodeIdList()),AnNsfzPerson::getNodeId, request.getNodeIdList())
                        .orderByDesc(AnNsfzPerson::getUpdateTime)
        );
    }

    public Object detail(DetailRequest request) {
        AnNsfzPerson nsfzPerson = baseMapper.selectById(request.getPersonId());
        Map<String, String> organizationPaths = IocBeanUtil.getBean(NsfzTreeService.class).getOrganizationPaths(Collections.singletonList(nsfzPerson.getNodeId()));
        nsfzPerson.setNodeId(organizationPaths.get(nsfzPerson.getNodeId()));
        if (nsfzPerson.getPersonType() != null && nsfzPerson.getPersonType().equals("学生")){
            nsfzPerson.setPersonType("1");
        }else {
            nsfzPerson.setPersonType("2");
        }
        return nsfzPerson;
    }

    public void init(FlyStudent flyStudent) {
        AnNsfzPerson nsfzPerson = new AnNsfzPerson();
        nsfzPerson.setName(flyStudent.getUserName());
        nsfzPerson.setNumber(flyStudent.getId());
        nsfzPerson.setPersonType("学生");
        nsfzPerson.setIdCard(flyStudent.getIdCardNo());
        nsfzPerson.setMobile(flyStudent.getMobile());
        nsfzPerson.setNodeId(flyStudent.getUserClassId());
        baseMapper.insert(nsfzPerson);
    }


    public List<AnNsfzPerson> all() {
        return baseMapper.selectList(new QueryWrapper<>());
    }

    public Map<Integer, Long> statistics() {
        Map<Integer, Long> stringStringMap=new HashMap<>();
        stringStringMap.put(1,baseMapper.selectCount(new LambdaQueryWrapper<AnNsfzPerson>().eq(AnNsfzPerson::getIsDeleted,0)));
        stringStringMap.put(3,baseMapper.selectCount(new LambdaQueryWrapper<AnNsfzPerson>()
                .eq(AnNsfzPerson::getIsDeleted,0)
                .isNotNull(AnNsfzPerson::getAvatar)
        ));
        stringStringMap.put(5,baseMapper.selectCount(new LambdaQueryWrapper<AnNsfzPerson>()
                .eq(AnNsfzPerson::getIsDeleted,0)
                .isNotNull(AnNsfzPerson::getCardNumber)
        ));
        return stringStringMap;
    }

    public AnNsfzPerson selectByNumber(String number) {
        return baseMapper.selectOne(new LambdaQueryWrapper<AnNsfzPerson>()
                .eq(AnNsfzPerson::getNumber, number));
    }

    public void synPerson(List<PersonListResponse.PersonItem> listBaseResponse) throws IOException {
        // 查询数据库中现有的所有数据
        List<AnNsfzPerson> existingList = baseMapper.selectList(new QueryWrapper<AnNsfzPerson>()
                .lambda()
                .eq(AnNsfzPerson::getIsDeleted, 0)
        );

        // 创建现有数据的number映射，便于快速查找
        Map<String, AnNsfzPerson> existingMap = existingList.stream()
                .collect(Collectors.toMap(
                        AnNsfzPerson::getNumber,
                        Function.identity(),
                        (existing, replacement) -> replacement
                ));

        // 创建新数据的number映射
        Map<String, PersonListResponse.PersonItem> newPersonMap = listBaseResponse.stream()
                .filter(item -> item.getCode() != null)
                .collect(Collectors.toMap(
                        PersonListResponse.PersonItem::getCode,
                        Function.identity(),
                        (existing, replacement) -> replacement
                ));

        // 1. 需要新增的数据
        List<AnNsfzPerson> toInsert = new ArrayList<>();
        for (AnNsfzPerson jsdPerson : existingList) {
            if (jsdPerson.getNumber()!=null && !newPersonMap.containsKey(jsdPerson.getNumber())){
                toInsert.add(jsdPerson);
            }
        }

        // 2. 需要更新的数据
        List<PersonListResponse.PersonItem> toUpdate = new ArrayList<>();
        List<AnNsfzPerson> initUpdate = new ArrayList<>();
        for (AnNsfzPerson existingPerson : existingList) {
            String number = existingPerson.getNumber();
            if (newPersonMap.containsKey(number)) {
                // 检查数据是否发生变化，如果变化则需要更新
                PersonListResponse.PersonItem newItem = newPersonMap.get(number);
                AnNsfzPerson updatedPerson = convertToJsdPerson(newItem);
                updatedPerson.setId(existingPerson.getId());
                if (isPersonDataChanged(existingPerson, updatedPerson)) {
                    newItem.setCode( number);
                    newItem.setCardNum(existingPerson.getCardNumber());
                    newItem.setName(existingPerson.getName());
                    if (existingPerson.getAvatar() != null) {
                        String avatarPath = existingPerson.getAvatar().replace("http://172.21.0.213/prod-api", "");
                        BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse = personService.faceQuality(null,new File(avatarPath));
                        log.info("上传图片成功:{}",fileUploadResponseBaseResponse);
                        if (fileUploadResponseBaseResponse.getCode()==0){
                            newItem.setImageUri(fileUploadResponseBaseResponse.getData().getUri());
                            updatedPerson.setPangGuAvatar(fileUploadResponseBaseResponse.getData().getUri());
                        }
                    }
                    toUpdate.add(newItem);
                }

                //初始化的使用使用的
                initUpdate.add(updatedPerson);
            }
        }

        if (!initUpdate.isEmpty()){
            initData(initUpdate);
        }

        // 3. 需要删除的数据
        List<PersonListResponse.PersonItem> toDelete = new ArrayList<>();
        for (PersonListResponse.PersonItem personItem : listBaseResponse) {
            if (!existingMap.containsKey(personItem.getCode())) {
                toDelete.add(personItem);
            }
        }

        // 执行批量操作
        if (!toInsert.isEmpty()) {
            List<PersonRequest> basePersonRequests = new ArrayList<>();
            for (AnNsfzPerson jsdPerson : toInsert) {
                PersonRequest basePersonRequest = new PersonRequest();
                basePersonRequest.setName(jsdPerson.getName());
                basePersonRequest.setCode(jsdPerson.getNumber());
                basePersonRequest.setType(1);
                basePersonRequest.setOrgUuid("0");
                basePersonRequest.setCardNum(jsdPerson.getCardNumber());
                basePersonRequests.add(basePersonRequest);
            }

            int batchSize = 10;
            for (int i = 0; i < basePersonRequests.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, basePersonRequests.size());
                List<PersonRequest> batch = basePersonRequests.subList(i, endIndex);
                BaseResponse<AddPersonResponse> addPersonResponseBaseResponse = personService.addPerson(batch);
                anNsfzRecordService.insertJsd(addPersonResponseBaseResponse);
            }
        }

        if (!toDelete.isEmpty()) {
            int batchSize = 50;
            List<PersonListResponse.PersonItem> deleteList = new ArrayList<>(toDelete);

            for (int i = 0; i < deleteList.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, deleteList.size());
                List<PersonListResponse.PersonItem> batch = deleteList.subList(i, endIndex);

                // 提取UUID列表用于删除外部系统数据
                List<String> uuidList = batch.stream()
                        .map(PersonListResponse.PersonItem::getUuid)
                        .collect(Collectors.toList());

                // 调用外部系统删除接口
                if (!uuidList.isEmpty()) {
                    DeletePersonRequest deletePersonRequest = new DeletePersonRequest(uuidList);

                    // 实现3次重试机制
                    BaseResponse<DeletePersonResponse> deletePersonResponseBaseResponse = executeDeleteWithRetry(
                            () -> personService.deletePerson(deletePersonRequest), 3, 1000, uuidList);

                    anNsfzRecordService.deleteJsd(deletePersonResponseBaseResponse);
                }
            }


        }

        if (!toUpdate.isEmpty()) {
            for (PersonListResponse.PersonItem item : toUpdate) {
                UpdatePerson updatePerson = new UpdatePerson();
                updatePerson.setUuid(item.getUuid());
                updatePerson.setName(item.getName());
                updatePerson.setCardNum(item.getCardNum());
                updatePerson.setCode(item.getCode());
                updatePerson.setImageUri(item.getImageUri());
                // 实现3次重试机制
                BaseResponse<Object> voidBaseResponse = executeWithRetry(() ->
                        personService.updatePerson(updatePerson), 3, 1000, item);
                anNsfzRecordService.updateJsd(voidBaseResponse,updatePerson);
            }
        }
    }

    private BaseResponse<DeletePersonResponse> executeDeleteWithRetry(
            java.util.function.Supplier<BaseResponse<DeletePersonResponse>> operation,
            int maxRetries,
            long delayMs,
            List<String> uuidList) {
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                return operation.get();
            } catch (Exception e) {
                attempt++;
                log.warn("删除人员信息[UUID:{}]第{}次尝试失败: {}", uuidList, attempt, e.getMessage());

                if (attempt < maxRetries) {
                    try {
                        TimeUnit.MILLISECONDS.sleep(delayMs * attempt); // 递增延迟时间
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        log.warn("删除重试过程被中断");
                        break;
                    }
                }
            }
        }

        log.error("删除人员信息[UUID:{}]重试{}次后仍然失败", uuidList, maxRetries);
        BaseResponse<DeletePersonResponse> failedResponse = new BaseResponse<>();
        failedResponse.setCode(-1);
        failedResponse.setMsg("删除失败，UUID列表: " + uuidList);
        return failedResponse;
    }

    private BaseResponse<Object> executeWithRetry(java.util.function.Supplier<BaseResponse<Object>> operation,
                                                  int maxRetries, long delayMs, PersonListResponse.PersonItem item) {
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                return operation.get();
            } catch (Exception e) {
                attempt++;
                log.warn("更新人员信息[编号:{}]第{}次尝试失败: {}", item.getCode(), attempt, e.getMessage());

                if (attempt < maxRetries) {
                    try {
                        TimeUnit.MILLISECONDS.sleep(delayMs * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        log.warn("重试过程被中断，跳过当前人员[编号:{}]", item.getCode());
                        break;
                    }
                }
            }
        }
        log.error("更新人员信息[编号:{}]重试{}次后仍然失败", item.getCode(), maxRetries);
        BaseResponse<Object> failedResponse = new BaseResponse<>();
        failedResponse.setCode(-1);
        failedResponse.setMsg("更新失败，人员编号: " + item.getCode());
        return failedResponse;
    }

    private AnNsfzPerson convertToJsdPerson(PersonListResponse.PersonItem item) {
        AnNsfzPerson person = new AnNsfzPerson();
        person.setNumber(item.getCode());
        person.setName(item.getName());
        person.setPangGuAvatar(item.getImageUri());
        person.setUuid(item.getUuid());
        person.setCardNumber(item.getCardNum());
        return person;
    }

    private boolean isPersonDataChanged(AnNsfzPerson existing, AnNsfzPerson updated) {
        // 比较关键字段，根据实际业务需求调整
        return !Objects.equals(existing.getName(), updated.getName()) ||
                !Objects.equals(existing.getCardNumber(), updated.getCardNumber()) ||
                (existing.getAvatar()!=null &&  StringUtils.isBlank(updated.getPangGuAvatar())) ||
                !Objects.equals(existing.getPangGuAvatar(), updated.getPangGuAvatar());
    }

    private void initData(List<AnNsfzPerson> initUpdate) {
        if (initUpdate == null || initUpdate.isEmpty()) {
            return;
        }

        int batchSize = 100;
        List<List<AnNsfzPerson>> batches = new ArrayList<>();

        // 分批处理
        for (int i = 0; i < initUpdate.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, initUpdate.size());
            batches.add(initUpdate.subList(i, endIndex));
        }

        ExecutorService executor = Executors.newFixedThreadPool(20);
        try {
            List<CompletableFuture<Void>> futures = batches.stream()
                    .map(batch -> CompletableFuture.runAsync(() -> processBatch(batch), executor))
                    .toList();

            // 等待所有任务完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    private void processBatch(List<AnNsfzPerson> batch) {
        for (AnNsfzPerson person : batch) {
            if (person.getNumber() != null) {
                UpdateWrapper<AnNsfzPerson> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("number", person.getNumber())
                        .set("pang_gu_avatar", person.getPangGuAvatar())
                        .set("uuid", person.getUuid());

                baseMapper.update(updateWrapper);
                log.info("更新人员信息: {}", person.getNumber());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateV1(String uuid,Long id) {
        baseMapper.update(new UpdateWrapper<AnNsfzPerson>().lambda().set(AnNsfzPerson::getUuid,uuid).eq(AnNsfzPerson::getId,id));
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateV1(String uuid,Long id,String url) {
        baseMapper.update(new UpdateWrapper<AnNsfzPerson>().lambda()
                .set(AnNsfzPerson::getPangGuAvatar,url)
                .set(AnNsfzPerson::getUuid,uuid).eq(AnNsfzPerson::getId,id));
    }

    public void upload(AnNsfzPerson face) throws IOException {
        List<PersonRequest> basePersonRequests = new ArrayList<>();
        PersonRequest basePersonRequest = new PersonRequest();
        if (StringUtils.isNotBlank(face.getAvatar())){
            BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse = personService.faceQuality(null,new File(face.getAvatar()));
            if (fileUploadResponseBaseResponse.getCode()!=0){
                throw new RuntimeException(fileUploadResponseBaseResponse.getMsg());
            }
            basePersonRequest.setImageUri(fileUploadResponseBaseResponse.getData().getUri());
        }
        basePersonRequest.setName(face.getName());
        basePersonRequest.setCode(face.getNumber());
        basePersonRequest.setType(1);
        basePersonRequest.setOrgUuid("0");
        basePersonRequest.setCardNum(face.getCardNumber());
        basePersonRequests.add(basePersonRequest);
        BaseResponse<AddPersonResponse> addPersonResponseBaseResponse = personService.addPerson(basePersonRequests);
        anNsfzRecordService.insertJsd(addPersonResponseBaseResponse);
        if (addPersonResponseBaseResponse.getCode()==0 && !addPersonResponseBaseResponse.getData().getSuccesses().isEmpty()){
            face.setUuid(addPersonResponseBaseResponse.getData().getSuccesses().get(0).getUuid());
        }
        baseMapper.update(new UpdateWrapper<AnNsfzPerson>().lambda().set(AnNsfzPerson::getUuid,face.getUuid()).eq(AnNsfzPerson::getId,face.getId()));
    }
}