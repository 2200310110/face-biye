package com.youlai.boot.moudle.syn.jsd.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.face.model.request.IssueRequest;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.request.person.DeletePersonRequest;
import com.youlai.boot.moudle.pangu.model.request.person.PersonRequest;
import com.youlai.boot.moudle.pangu.model.request.person.UpdatePerson;
import com.youlai.boot.moudle.pangu.model.request.photo.DeletePersonImagesRequest;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.AddPersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonListResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.syn.jsd.mapper.JsdPersonMapper;
import com.youlai.boot.moudle.syn.jsd.model.PersonType;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPerson;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPersonHistory;
import com.youlai.boot.moudle.syn.jsd.model.request.DetailRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.PersonSynRequest;
import com.youlai.boot.moudle.syn.jsd.model.response.ChangeDetailResponse;
import com.youlai.boot.moudle.syn.jsd.model.response.SynRecordResponse;
import com.youlai.boot.moudle.syn.jsd.model.transfer.Transfer;
import com.youlai.boot.moudle.syn.jsd.service.JsdRecordService;
import com.youlai.boot.moudle.syn.jsd.util.HistoryUtil;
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
public class JsdPersonService extends ServiceImpl<JsdPersonMapper, JsdPerson> {

    @Resource
    private JsdPersonMapper jsdPersonMapper;

    @Resource
    private JsdRecordService jsdRecordService;

    @Resource
    private JsdPersonHistoryService jsdPersonHistoryService;

    @Resource
    private PersonService personService;

    @Resource
    private JsdTreeService jsdTreeService;

    public Page<SynRecordResponse> synRecord(PersonSynRequest request) {
        LambdaQueryWrapper<JsdPerson> queryWrapper = new QueryWrapper<JsdPerson>()
                .lambda()
                .exists("SELECT 1 FROM tb_jsd_person_history jph WHERE jph.jsd_person_id = tb_jsd_person.id")
                .like(StringUtils.isNotBlank(request.getName()), JsdPerson::getName, request.getName())
                .like(StringUtils.isNotBlank(request.getNumber()), JsdPerson::getNumber, request.getNumber())
                .like(StringUtils.isNotBlank(request.getPersonType()), JsdPerson::getPersonType, request.getPersonType())
                .eq(StringUtils.isNotBlank(request.getIsDeleted()), JsdPerson::getIsDeleted, request.getIsDeleted())
                .like(StringUtils.isNotBlank(request.getIdCard()), JsdPerson::getIdCard, request.getIdCard());


        Page<JsdPerson> detailList = baseMapper.selectPage(
                new Page<>(request.getPageNum(), request.getPageSize()),
                queryWrapper
        );
        List<Long> list1 = detailList.getRecords().stream().map(JsdPerson::getId).toList();


        Map<Long, ChangeDetailResponse> historyMap = jsdPersonHistoryService.getLatestHistoryByPersonIds(list1).stream()
                .collect(Collectors.toMap(
                        JsdPersonHistory::getJsdPersonId,
                        this::convertToDetailVO,
                        (existing, replacement) -> replacement // 如果有重复key，使用新的值
                ));


        List<SynRecordResponse> list = detailList.getRecords().stream().map(detail -> {
            SynRecordResponse response = new SynRecordResponse();
            response.setId(detail.getId());
            response.setName(detail.getName());
            response.setNumber(detail.getNumber());
            response.setPersonType(PersonType.fromDescription(detail.getPersonType()));
            response.setPersonState(detail.getIsDeleted() == 1 ? "失效" : "有效");
            response.setIdCard(detail.getIdCard());
            response.setMobile(detail.getMobile());
            response.setChangeDetail(historyMap.get(detail.getId()));
            return response;
        }).toList();

        Page<SynRecordResponse> page = new Page<>(request.getPageNum(), request.getPageSize());
        page.setRecords(list);
        page.setTotal(detailList.getTotal());
        return page;
    }

    private ChangeDetailResponse convertToDetailVO(JsdPersonHistory history) {
        ChangeDetailResponse vo = new ChangeDetailResponse();
        vo.setFieldName(history.getFieldName());
        vo.setOldValue(history.getOldValue());
        vo.setNewValue(history.getNewValue());
        vo.setChangeType(history.getChangeType());
        vo.setOperator(history.getOperator());
        vo.setChangeTime(history.getChangeTime());
        vo.setFieldNameDesc(HistoryUtil.getFieldDescription(history.getFieldName()));
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void customSaveOrUpdateBatch(Collection<JsdPerson> entityList,String username) {
        if (CollUtil.isEmpty(entityList)) {
            return;
        }

        List<JsdPerson> entities = new ArrayList<>(
                entityList.stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toMap(
                                JsdPerson::getNumber,
                                Function.identity(),
                                (existing, replacement) -> existing
                        )).values()
        );


        Map<String, JsdPerson> oldPersonMap;
        List<JsdPerson> oldPersons = baseMapper.selectList(
                new QueryWrapper<JsdPerson>()
        );
        oldPersonMap = oldPersons.stream()
                .collect(Collectors.toMap(JsdPerson::getNumber, Function.identity()));

        List<JsdPerson> toInsert = new ArrayList<>();
        List<JsdPerson> toUpdate = new ArrayList<>();

        for (JsdPerson entity : entities) {
            if (oldPersonMap.containsKey(entity.getNumber())) {
                toUpdate.add(entity);
            } else {
                toInsert.add(entity);
            }
        }

        // 批量插入
        if (!toInsert.isEmpty()) {
            saveBatch(toInsert);
        }

        if (!toUpdate.isEmpty()) {
            log.info("批量更新人员信息数量:{}", toUpdate.size());
            List<JsdPerson> validToUpdate = toUpdate.stream()
                    .filter(person -> person.getNumber() != null && !person.getNumber().isEmpty())
                    .toList();

            if (validToUpdate.isEmpty()) {
                log.info("没有有效的数据需要更新");
                return;
            }
            validToUpdate.parallelStream().forEach(person -> {
                try {
                    LambdaQueryWrapper<JsdPerson> updateWrapper = new LambdaQueryWrapper<JsdPerson>()
                            .eq(JsdPerson::getNumber, person.getNumber());
                    JsdPerson updatePerson = new JsdPerson();
                    updatePerson.setCardNumber(person.getCardNumber());
                    updatePerson.setPersonType(person.getPersonType());
                    updatePerson.setSex(person.getSex());
                    updatePerson.setIdCard(person.getIdCard());
                    updatePerson.setAvatar(person.getAvatar());
                    updatePerson.setMobile(person.getMobile());
                    updatePerson.setName(person.getName());
                    updatePerson.setIsDeleted(person.getIsDeleted());
                    updatePerson.setNodeId(person.getNodeId());
                    baseMapper.update(updatePerson, updateWrapper);
                }catch (Exception e){
                    log.info("person:{}",person);
                    log.error("更新人员信息失败",e);
                }


            });
            log.info("批量更新人员信息完成");
        }

        // 批量记录变更历史
        List<JsdPersonHistory> histories = new ArrayList<>();
        for (JsdPerson entity : toUpdate) {
            JsdPerson oldPerson = oldPersonMap.get(entity.getNumber());
            if (oldPerson != null) {
                // 收集变更历史记录
                List<JsdPersonHistory> changes = jsdPersonHistoryService.recordChangeList(oldPerson, entity, username);
                histories.addAll(changes);
            }
        }

        if (!histories.isEmpty()) {
            jsdPersonHistoryService.saveBatch(histories);
        }
    }

    public Object detail(DetailRequest request) {
        return baseMapper.selectById(request.getPersonId());
    }

    public Object personSyn(PersonSynRequest request) {
        if (StringUtils.isNotBlank(request.getNodeId())) {
            String nodeId = request.getNodeId();
            List<String> nodeList =jsdTreeService.findNodeList(nodeId);
            if (nodeList.isEmpty()){
                return new Page<>();
            }
            request.setNodeIdList(nodeList);
        }
        Page<JsdPerson> vcardinfoPage = baseMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()), new QueryWrapper<JsdPerson>().lambda()
                .like(StringUtils.isNotBlank(request.getName()), JsdPerson::getName, request.getName())
                .like(StringUtils.isNotBlank(request.getNumber()), JsdPerson::getNumber, request.getNumber())
                .eq(StringUtils.isNotBlank(request.getIsDeleted()), JsdPerson::getIsDeleted, request.getIsDeleted())
                .like(StringUtils.isNotBlank(request.getCardNumber()), JsdPerson::getCardNumber, request.getCardNumber())
                .like(StringUtils.isNotBlank(request.getPersonType()), JsdPerson::getPersonType, request.getPersonType())
                .like(StringUtils.isNotBlank(request.getIdCard()), JsdPerson::getIdCard, request.getIdCard())
                .between(request.getStartTime() != null && request.getEndTime() != null, JsdPerson::getUpdateTime, request.getStartTime(), request.getEndTime())
                .in(request.getNodeIdList() != null && !request.getNodeIdList().isEmpty(), JsdPerson::getNodeId, request.getNodeIdList())
        );
        return Transfer.V2(vcardinfoPage);
    }

    public void synPerson(List<PersonListResponse.PersonItem> listBaseResponse) {
        // 查询数据库中现有的所有数据
        List<JsdPerson> existingList = baseMapper.selectList(new QueryWrapper<JsdPerson>()
                .lambda()
                .eq(JsdPerson::getIsDeleted, 0)
        );

        // 创建现有数据的number映射，便于快速查找
        Map<String, JsdPerson> existingMap = existingList.stream()
                .collect(Collectors.toMap(
                        JsdPerson::getNumber,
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
        List<JsdPerson> toInsert = new ArrayList<>();
        for (JsdPerson jsdPerson : existingList) {
            if (jsdPerson.getNumber()!=null && !newPersonMap.containsKey(jsdPerson.getNumber())){
                toInsert.add(jsdPerson);
            }
        }

        // 2. 需要更新的数据
        List<PersonListResponse.PersonItem> toUpdate = new ArrayList<>();
        List<JsdPerson> initUpdate = new ArrayList<>();
        for (JsdPerson existingPerson : existingList) {
            String number = existingPerson.getNumber();
            if (newPersonMap.containsKey(number)) {
                // 检查数据是否发生变化，如果变化则需要更新
                PersonListResponse.PersonItem newItem = newPersonMap.get(number);
                JsdPerson updatedPerson = convertToJsdPerson(newItem);
                updatedPerson.setId(existingPerson.getId());
                if (isPersonDataChanged(existingPerson, updatedPerson)) {
                    newItem.setCode( number);
                    newItem.setCardNum(existingPerson.getCardNumber());
                    newItem.setName(existingPerson.getName());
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
            for (JsdPerson jsdPerson : toInsert) {
                PersonRequest basePersonRequest = new PersonRequest();
                basePersonRequest.setName(jsdPerson.getName());
                basePersonRequest.setCode(jsdPerson.getNumber());
                basePersonRequest.setType(1);
                basePersonRequest.setOrgUuid("0");
                basePersonRequest.setCardNum(jsdPerson.getCardNumber());
                basePersonRequests.add(basePersonRequest);
            }

            // 按每批200条记录进行分批处理
            int batchSize = 200;
            for (int i = 0; i < basePersonRequests.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, basePersonRequests.size());
                List<PersonRequest> batch = basePersonRequests.subList(i, endIndex);
                BaseResponse<AddPersonResponse> addPersonResponseBaseResponse = personService.addPerson(batch);
                jsdRecordService.insertJsd(addPersonResponseBaseResponse);
            }
        }

        if (!toDelete.isEmpty()) {
            int batchSize = 100;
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

                    jsdRecordService.deleteJsd(deletePersonResponseBaseResponse);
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
                // 实现3次重试机制
                BaseResponse<Object> voidBaseResponse = executeWithRetry(() ->
                        personService.updatePerson(updatePerson), 3, 1000, item);
                jsdRecordService.updateJsd(voidBaseResponse,updatePerson);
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


    private void initData(List<JsdPerson> initUpdate) {
        if (initUpdate == null || initUpdate.isEmpty()) {
            return;
        }

        int batchSize = 100;
        List<List<JsdPerson>> batches = new ArrayList<>();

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


    private void processBatch(List<JsdPerson> batch) {
        for (JsdPerson person : batch) {
            if (person.getNumber() != null) {
                UpdateWrapper<JsdPerson> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("number", person.getNumber())
                        .set("pang_gu_avatar", person.getPangGuAvatar())
                        .set("uuid", person.getUuid());

                baseMapper.update(updateWrapper);
                log.info("更新人员信息: {}", person.getNumber());
            }
        }
    }


    // 将PersonItem转换为JsdPerson实体
    private JsdPerson convertToJsdPerson(PersonListResponse.PersonItem item) {
        JsdPerson person = new JsdPerson();
        person.setNumber(item.getCode());
        person.setName(item.getName());
        person.setPangGuAvatar(item.getImageUri());
        person.setUuid(item.getUuid());
        person.setCardNumber(item.getCardNum());
        return person;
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

    // 检查数据是否发生变化
    private boolean isPersonDataChanged(JsdPerson existing, JsdPerson updated) {
        // 比较关键字段，根据实际业务需求调整
        return !Objects.equals(existing.getName(), updated.getName()) ||
                !Objects.equals(existing.getCardNumber(), updated.getCardNumber());
    }


    public JsdPerson selectByNumber(String number) {
        return baseMapper.selectOne(new LambdaQueryWrapper<JsdPerson>()
                .eq(JsdPerson::getNumber, number));
    }

    public Page<JsdPerson> jsdIssue(IssueRequest request) {
        return baseMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<JsdPerson>()
                        .like(StringUtils.isNotBlank(request.getName()),JsdPerson::getName, request.getName())
                        .like(StringUtils.isNotBlank(request.getNumber()),JsdPerson::getNumber, request.getNumber())
                        .like(StringUtils.isNotBlank(request.getStudentId()),JsdPerson::getStudentId, request.getStudentId())
                        .isNull(StringUtils.isNotBlank(request.getIssueFace()) && "4".equals(request.getIssueFace()),JsdPerson::getPangGuAvatar)
                        .isNotNull(StringUtils.isNotBlank(request.getIssueFace()) && "1".equals(request.getIssueFace()),JsdPerson::getPangGuAvatar)
                        .like(request.getState()!=null,JsdPerson::getIsDeleted, request.getState())
                        .and(CollectionUtils.isEmpty(request.getCodeList()), wrapper ->
                                wrapper.isNull(JsdPerson::getPersonType))
                        .in(CollectionUtils.isNotEmpty(request.getCodeList()),JsdPerson::getPersonType, request.getCodeList())
                        .isNotNull(StringUtils.isNotBlank(request.getIssuePerson()) && "1".equals(request.getIssuePerson())
                               ,JsdPerson::getUuid)
                        .isNull(StringUtils.isNotBlank(request.getIssuePerson()) && "4".equals(request.getIssuePerson())
                                ,JsdPerson::getUuid)
                        .between(request.getStartTime()!=null && request.getEndTime()!=null,JsdPerson::getUpdateTime,request.getStartTime(),request.getEndTime())
                        .in(CollectionUtils.isNotEmpty(request.getNodeIdList()),JsdPerson::getNodeId, request.getNodeIdList())
                        .orderByDesc(JsdPerson::getUpdateTime)
        );
    }

    public Map<Integer, Long> statistics() {
        Map<Integer, Long> stringStringMap=new HashMap<>();
        stringStringMap.put(1,baseMapper.selectCount(new LambdaQueryWrapper<JsdPerson>().eq(JsdPerson::getIsDeleted,0)));
        stringStringMap.put(3,baseMapper.selectCount(new LambdaQueryWrapper<JsdPerson>()
                        .eq(JsdPerson::getIsDeleted,0)
                        .isNotNull(JsdPerson::getAvatar)
                ));
        stringStringMap.put(5,baseMapper.selectCount(new LambdaQueryWrapper<JsdPerson>()
                .eq(JsdPerson::getIsDeleted,0)
                .isNotNull(JsdPerson::getCardNumber)
        ));
        return stringStringMap;
    }

    public void upload(JsdPerson face) throws IOException {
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
        jsdRecordService.insertJsd(addPersonResponseBaseResponse);
        if (addPersonResponseBaseResponse.getCode()==0 && !addPersonResponseBaseResponse.getData().getSuccesses().isEmpty()){
            face.setUuid(addPersonResponseBaseResponse.getData().getSuccesses().get(0).getUuid());
        }
        baseMapper.update(new UpdateWrapper<JsdPerson>().lambda().set(JsdPerson::getUuid,face.getUuid()).eq(JsdPerson::getId,face.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateV1(String uuid,Long id) {
        baseMapper.update(new UpdateWrapper<JsdPerson>().lambda().set(JsdPerson::getUuid,uuid).eq(JsdPerson::getId,id));
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateV1(String uuid,Long id,String url) {
        baseMapper.update(new UpdateWrapper<JsdPerson>().lambda()
                .set(JsdPerson::getAvatar,url)
                .set(JsdPerson::getUuid,uuid).eq(JsdPerson::getId,id));
    }

    public List<JsdPerson> synRecordV1() {
        return baseMapper.selectList(new QueryWrapper<JsdPerson>().lambda()
                .eq(JsdPerson::getIsDeleted,0)
                .isNotNull(JsdPerson::getAvatar )
        );
    }

    public void deleteNeedDeleteFace() {
        List<JsdPerson> existingList = baseMapper.selectList(new QueryWrapper<JsdPerson>());

        List<String> deleteUuidList = existingList.stream()
                .filter(jsdPerson -> jsdPerson.getAvatar() != null && jsdPerson.getUuid() != null)
                .map(JsdPerson::getUuid)
                .collect(Collectors.toList());
        if (!deleteUuidList.isEmpty()) {
            // 分批处理，每100人一批
            int batchSize = 100;
            for (int i = 0; i < deleteUuidList.size(); i += batchSize) {
                try {
                    int endIndex = Math.min(i + batchSize, deleteUuidList.size());
                    List<String> batchUuids = deleteUuidList.subList(i, endIndex);
                    DeletePersonImagesRequest deletePersonImagesRequest = new DeletePersonImagesRequest();
                    deletePersonImagesRequest.setUuidList(batchUuids);
                    personService.deletePersonAvatar(deletePersonImagesRequest);
                    log.info("删除人员图片数量:{}", batchUuids.size());
                }catch (Exception e){
                    log.error("删除人员图片失败",e);
                }
            }
        }
    }
}