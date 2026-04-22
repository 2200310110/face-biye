package com.youlai.boot.moudle.syn.nsfz.service.xz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.config.IocBeanUtil;
import com.youlai.boot.moudle.collect.model.CollectType;
import com.youlai.boot.moudle.collect.service.CollectService;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.face.model.request.DeleteFaceRequest;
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
import com.youlai.boot.moudle.syn.jsd.model.request.DetailRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.PersonSynRequest;
import com.youlai.boot.moudle.syn.jsd.model.response.ChangeDetailResponse;
import com.youlai.boot.moudle.syn.jsd.model.response.SynRecordResponse;
import com.youlai.boot.moudle.syn.jsd.util.HistoryUtil;
import com.youlai.boot.moudle.syn.nsfz.api.NsfzApi;
import com.youlai.boot.moudle.syn.nsfz.api.ShieldSyncApp;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyDept;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyResp;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyStudent;
import com.youlai.boot.moudle.syn.nsfz.mapper.xz.NsfzPersonMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzPersonHistory;
import com.youlai.boot.moudle.syn.nsfz.model.model.IdIssue1DTO;
import com.youlai.boot.moudle.syn.nsfz.model.model.LeaveBo;
import com.youlai.boot.moudle.syn.nsfz.service.impl.NsfzPersonHistoryService;
import com.youlai.boot.moudle.syn.nsfz.service.xz.NsfzRecordService;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.transfer.xz.Transfer;
import com.youlai.boot.moudle.syn.nsfz.util.HuaRunBatchInsertSimpleHelper;
import com.youlai.boot.moudle.syn.nsfz.util.IDUtils;
import com.youlai.boot.moudle.syn.nsfz.util.PersonAvatarZipUtil;
import com.youlai.boot.moudle.syn.nsfz.util.SendMessageUtils;
import com.youlai.boot.moudle.tree.model.response.TreeResponse;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import com.youlai.boot.moudle.ws.model.BatchVo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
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
public class NsfzPersonService extends ServiceImpl<NsfzPersonMapper, NsfzPerson> {

    @Resource
    private NsfzPersonHistoryService nsfzPersonHistoryService;

    @Resource
    private HuaRunBatchInsertSimpleHelper huaRunBatchInsertSimpleHelper;

    @Resource
    private NsfzTreeService nsfzTreeService;

    @Resource
    ShieldSyncApp shieldSyncApp;

    @Resource
    private PersonService personService;

    @Resource
    private NsfzRecordService nsfzRecordService;

    @Resource
    private VariableService variableService;

    @Value("${oss.local.storage-path}")
    private String storagePath;

    @Value("${picService}")
    private String picService;

    @Resource
    private CollectService collectService;

    public Page<NsfzPerson> jsdIssue(IssueRequest request) {
        return baseMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<NsfzPerson>()
                        .like(StringUtils.isNotBlank(request.getName()),NsfzPerson::getName, request.getName())
                        .like(StringUtils.isNotBlank(request.getNumber()),NsfzPerson::getNumber, request.getNumber())
                        .like(StringUtils.isNotBlank(request.getStudentId()),NsfzPerson::getStudentId, request.getStudentId())
                        .isNull(StringUtils.isNotBlank(request.getIssueFace()) && "4".equals(request.getIssueFace()),NsfzPerson::getPangGuAvatar)
                        .isNotNull(StringUtils.isNotBlank(request.getIssueFace()) && "1".equals(request.getIssueFace()),NsfzPerson::getPangGuAvatar)
                        .like(request.getState()!=null,NsfzPerson::getIsDeleted, request.getState())
                        .and(CollectionUtils.isEmpty(request.getCodeList()), wrapper ->
                                wrapper.isNull(NsfzPerson::getPersonType))
                        .in(CollectionUtils.isNotEmpty(request.getCodeList()),NsfzPerson::getPersonType, request.getCodeList())
                        .isNotNull(StringUtils.isNotBlank(request.getIssuePerson()) && "1".equals(request.getIssuePerson())
                                ,NsfzPerson::getUuid)
                        .isNull(StringUtils.isNotBlank(request.getIssuePerson()) && "4".equals(request.getIssuePerson())
                                ,NsfzPerson::getUuid)
                        .between(request.getStartTime()!=null && request.getEndTime()!=null,NsfzPerson::getUpdateTime,request.getStartTime(),request.getEndTime())
                        .in(CollectionUtils.isNotEmpty(request.getNodeIdList()),NsfzPerson::getNodeId, request.getNodeIdList())
                        .orderByDesc(NsfzPerson::getUpdateTime)
        );
    }

    public Page<SynRecordResponse> synRecord(PersonSynRequest request) {
        if (StringUtils.isNotBlank(request.getPersonType())){
            if (request.getPersonType().equals("1")){
                request.setPersonType("学生");
            }
            if (request.getPersonType().equals("2")){
                request.setPersonType("教职工");
            }
        }
        LambdaQueryWrapper<NsfzPerson> queryWrapper = new QueryWrapper<NsfzPerson>()
                .lambda()
                .exists("SELECT 1 FROM tb_nsfz_person_history jph WHERE jph.nsfz_person_id = tb_nsfz_person.id")
                .like(StringUtils.isNotBlank(request.getName()), NsfzPerson::getName, request.getName())
                .like(StringUtils.isNotBlank(request.getNumber()), NsfzPerson::getNumber, request.getNumber())
                .like(StringUtils.isNotBlank(request.getMobile()), NsfzPerson::getMobile, request.getMobile())
                .like(StringUtils.isNotBlank(request.getPersonType()), NsfzPerson::getPersonType, request.getPersonType())
                .eq(StringUtils.isNotBlank(request.getIsDeleted()), NsfzPerson::getIsDeleted, request.getIsDeleted())
                .like(StringUtils.isNotBlank(request.getIdCard()), NsfzPerson::getIdCard, request.getIdCard());


        Page<NsfzPerson> detailList = baseMapper.selectPage(
                new Page<>(request.getPageNum(), request.getPageSize()),
                queryWrapper
        );
        List<Long> list1 = detailList.getRecords().stream().map(NsfzPerson::getId).toList();


        Map<Long, ChangeDetailResponse> historyMap = nsfzPersonHistoryService.getLatestHistoryByPersonIds(list1).stream()
                .collect(Collectors.toMap(
                        NsfzPersonHistory::getNsfzPersonId,
                        this::convertToDetailVO,
                        (existing, replacement) -> replacement
                ));


        List<SynRecordResponse> list = detailList.getRecords().stream().map(detail -> {
            SynRecordResponse response = new SynRecordResponse();
            response.setId(detail.getId());
            response.setName(detail.getName());
            response.setNumber(detail.getNumber());
            response.setPersonType(detail.getPersonType());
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

    private ChangeDetailResponse convertToDetailVO(NsfzPersonHistory history) {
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

    public Object detail(DetailRequest request) {
        NsfzPerson nsfzPerson = baseMapper.selectById(request.getPersonId());
        Map<String, String> organizationPaths = IocBeanUtil.getBean(NsfzTreeService.class).getOrganizationPaths(Collections.singletonList(nsfzPerson.getNodeId()));
        nsfzPerson.setNodeId(organizationPaths.get(nsfzPerson.getNodeId()));
        if (nsfzPerson.getPersonType() != null && nsfzPerson.getPersonType().equals("学生")){
            nsfzPerson.setPersonType("1");
        }else {
            nsfzPerson.setPersonType("2");
        }
        return nsfzPerson;
    }

    public Object personSyn(PersonSynRequest request) {
        if (StringUtils.isNotBlank(request.getNodeId())) {
            String nodeId = request.getNodeId();
            List<String> nodeList =nsfzTreeService.findNodeList(nodeId);
            if (nodeList.isEmpty()){
                return new Page<>();
            }
            request.setNodeIdList(nodeList);
        }
        if (StringUtils.isNotBlank(request.getPersonType())){
            if (request.getPersonType().equals("1")){
                request.setPersonType("学生");
            }
            if (request.getPersonType().equals("2")){
                request.setPersonType("教职工");
            }
        }

        final LambdaQueryWrapper<NsfzPerson> queryWrapper = new QueryWrapper<NsfzPerson>().lambda()
                .like(StringUtils.isNotBlank(request.getName()), NsfzPerson::getName, request.getName())
                .like(StringUtils.isNotBlank(request.getNumber()), NsfzPerson::getNumber, request.getNumber())
                .like(StringUtils.isNotBlank(request.getMobile()), NsfzPerson::getMobile, request.getMobile())
                .eq(StringUtils.isNotBlank(request.getIsDeleted()), NsfzPerson::getIsDeleted, request.getIsDeleted())
                .like(StringUtils.isNotBlank(request.getCardNumber()), NsfzPerson::getCardNumber, request.getCardNumber())
                .like(StringUtils.isNotBlank(request.getPersonType()), NsfzPerson::getPersonType, request.getPersonType())
                .like(StringUtils.isNotBlank(request.getIdCard()), NsfzPerson::getIdCard, request.getIdCard())
                .between(request.getStartTime() != null && request.getEndTime() != null, NsfzPerson::getUpdateTime, request.getStartTime(), request.getEndTime())
                .in(request.getNodeIdList() != null && !request.getNodeIdList().isEmpty(), NsfzPerson::getNodeId, request.getNodeIdList());
        if (StringUtils.isNotBlank(request.getExportType()) && StringUtils.isNotBlank(request.getUid())){
            final List<NsfzPerson> nsfzPeople = baseMapper.selectList(queryWrapper);

            // 生成 ZIP 文件路径
            String zipDir = storagePath + "export" + File.separator;
            File zipDirFile = new File(zipDir);
            if (!zipDirFile.exists()) {
                zipDirFile.mkdirs();
            }

            String timestamp = String.valueOf(System.currentTimeMillis());
            String zipFileName = "人脸照片" + timestamp + ".zip";
            String zipFilePath = zipDir + zipFileName;

            // 获取当前用户 ID（从请求中获取，这里假设 request 中有 uid 字段）
            String uid = request.getUid();
	        try {
		        Thread.sleep(2000);
	        } catch (InterruptedException e) {
		        throw new RuntimeException(e);
	        }
	        // 异步打包并推送进度
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return PersonAvatarZipUtil.zipPersonAvatars(
                            nsfzPeople,
                            zipFilePath,
                            storagePath,
                            PersonAvatarZipUtil.NameRule.NUMBER,
                            uid
                    );
                } catch (Exception e) {
                    log.error("头像打包异常", e);
                    SendMessageUtils.getMessage("打包失败：" + e.getMessage(), uid);
                    return null;
                }
            });


            // 立即返回，前端通过 WebSocket 接收进度
            Map<String, Object> result = new HashMap<>();
            result.put("message", "开始打包，请留意实时进度通知");
            result.put("totalCount", nsfzPeople.size());

            return result;
        }else {
            Page<NsfzPerson> vcardinfoPage = baseMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()), queryWrapper);
            return Transfer.V2(vcardinfoPage);
        }
    }

    public void init(FlyStudent flyStudent) {
        NsfzPerson nsfzPerson = new NsfzPerson();
        nsfzPerson.setName(flyStudent.getUserName());
        nsfzPerson.setNumber(flyStudent.getId());
        nsfzPerson.setPersonType("学生");
        nsfzPerson.setIdCard(flyStudent.getIdCardNo());
        nsfzPerson.setMobile(flyStudent.getMobile());
        nsfzPerson.setNodeId(flyStudent.getUserClassId());
        baseMapper.insert(nsfzPerson);
    }

    public void initV1(List<FlyStudent> studentList,String string,List<NsfzPerson> studentListV1,String username) {
        List<NsfzPerson> nsfzPeople=studentListV1
                .stream().filter(nsfzPerson -> nsfzPerson.getPersonType().equals("学生"))
                .filter(nsfzPerson -> nsfzPerson.getNodeId().equals(string))
                .collect(Collectors.toList());
        List<NsfzPerson> list=new ArrayList<>();
        for (FlyStudent flyStudent : studentList) {
            log.info("开始同步学生：{}", flyStudent.getUserName());
            NsfzPerson nsfzPerson = new NsfzPerson();
            nsfzPerson.setName(flyStudent.getUserName());
            FlyResp<String> schoolNoByStudentInSchool = shieldSyncApp.parseObject(shieldSyncApp.getSchoolNoByStudentInSchool(flyStudent.getId(), ShieldSyncApp.FLAY_ID), String.class);
            if ("1".equals(schoolNoByStudentInSchool.getCode())) {
                nsfzPerson.setNumber(schoolNoByStudentInSchool.getData());
            }
            if (flyStudent.getIdCardNo().length() == 18) {
                nsfzPerson.setSex(IDUtils.judgeSex(flyStudent.getIdCardNo()));
            }

//            FlyResp<String> cardNo = shieldSyncApp.parseObject(shieldSyncApp.getSucOneCardByUserId(flyStudent.getId()), String.class);
//            nsfzPerson.setCardNumber(cardNo.getData());

            nsfzPerson.setPersonType("学生");
            nsfzPerson.setIdCard(flyStudent.getIdCardNo());
//            nsfzPerson.setAvatar(flyStudent.getUserPhoto());
            nsfzPerson.setMobile(flyStudent.getMobile());

            nsfzPerson.setNodeId(string);
            list.add(nsfzPerson);
        }

        List<NsfzPerson> insert=new ArrayList<>();
        List<NsfzPerson> update=new ArrayList<>();
        List<NsfzPerson> delete=new ArrayList<>();

        // 创建学号集合用于快速查找
        Set<String> currentNumbers = list.stream()
                .map(NsfzPerson::getNumber)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 找出需要删除的记录（在nsfzPeople中存在但在list中不存在）
        for (NsfzPerson nsfzPerson : nsfzPeople) {
            if (!currentNumbers.contains(nsfzPerson.getNumber())) {
                delete.add(nsfzPerson);
            }
        }

        // 处理新增和更新的记录
        for (NsfzPerson person : list) {
            boolean found = false;
            for (NsfzPerson nsfzPerson : nsfzPeople) {
                if (person.getNumber() != null && person.getNumber().equals(nsfzPerson.getNumber())) {
                    person.setId(nsfzPerson.getId());
                    person.setAbnormal(0);
                    update.add(person);
                    found = true;
                    break;
                }
            }
            if (!found) {
                insert.add(person);
            }
        }

        if (!insert.isEmpty()){
            saveBatch(insert);
        }
        if (!update.isEmpty()){
            updateBatchById(update);
        }

        if (!delete.isEmpty()){
            for (Long id : delete.stream().map(NsfzPerson::getId).toList()) {
                baseMapper.update(new NsfzPerson(), new UpdateWrapper<NsfzPerson>().lambda().eq(NsfzPerson::getId, id).set(NsfzPerson::getAbnormal, 1));
            }
        }

        recordChange(nsfzPeople,username,"学生");
    }

    public List<NsfzPerson> all() {
        return baseMapper.selectList(new QueryWrapper<>());
    }

    public void initV2(List<FlyStudent> teachers, List<NsfzPerson> teacherList,String username) {
        List<NsfzPerson> list = new ArrayList<>();

        List<NsfzPerson> nsfzPeople=teacherList.stream().filter(nsfzPerson -> "教职工".equals(nsfzPerson.getPersonType())).collect(Collectors.toList());

        ExecutorService executorService = Executors.newFixedThreadPool(20);

        try {
            // 使用CompletableFuture并行处理每个教师
            List<CompletableFuture<NsfzPerson>> futures = new ArrayList<>();

            for (FlyStudent teacher : teachers) {
                CompletableFuture<NsfzPerson> future = CompletableFuture.supplyAsync(() -> {
                    log.info("初始化教职工：{}", teacher.getUserName());
                    List<FlyDept> flyDeptList = IocBeanUtil.getBean(NsfzApi.class).listDepartmentByUserId(teacher.getId());
                    NsfzPerson nsfzPerson = new NsfzPerson();
                    nsfzPerson.setName(teacher.getUserName());

                    FlyResp<String> objectFlyListResp = shieldSyncApp.parseObject(
                            shieldSyncApp.getTeacherStaffNoInSchool(ShieldSyncApp.FLAY_ID, teacher.getId()),
                            String.class
                    );

                    if ("1".equals(objectFlyListResp.getCode()) && StringUtils.isNotBlank(objectFlyListResp.getData())) {
                        nsfzPerson.setNumber(objectFlyListResp.getData());
                    } else {
                        nsfzPerson.setNumber(teacher.getIdCardNo());
                    }

                    nsfzPerson.setPersonType("教职工");
                    nsfzPerson.setIdCard(teacher.getIdCardNo());

                    if (teacher.getIdCardNo().length() == 18) {
                        nsfzPerson.setSex(IDUtils.judgeSex(teacher.getIdCardNo()));
                    } else {
                        nsfzPerson.setSex("未知");
                    }

//                    FlyResp<String> cardNo = shieldSyncApp.parseObject(
//                            shieldSyncApp.getSucOneCardByUserId(teacher.getId()),
//                            String.class
//                    );
//                    nsfzPerson.setCardNumber(cardNo.getData());

//                    nsfzPerson.setAvatar(teacher.getUserPhoto());
                    nsfzPerson.setMobile(teacher.getMobile());

                    if (!flyDeptList.isEmpty()) {
                        nsfzPerson.setNodeId(flyDeptList.get(0).getId());
                    }

                    return nsfzPerson;
                }, executorService);

                futures.add(future);
            }

            // 等待所有任务完成并收集结果
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            // 收集所有处理结果
            for (CompletableFuture<NsfzPerson> future : futures) {
                try {
                    list.add(future.get());
                } catch (Exception e) {
                    log.error("处理教师数据时发生错误", e);
                }
            }

        } finally {
            // 关闭线程池
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        List<NsfzPerson> insert=new ArrayList<>();
        List<NsfzPerson> update=new ArrayList<>();
        List<NsfzPerson> delete=new ArrayList<>();

        // 创建学号集合用于快速查找
        Set<String> currentNumbers = list.stream()
                .map(NsfzPerson::getNumber)
                .filter(Objects::nonNull)

                .collect(Collectors.toSet());
        for (NsfzPerson nsfzPerson : nsfzPeople) {
            if (!currentNumbers.contains(nsfzPerson.getNumber())) {
                delete.add(nsfzPerson);
            }
        }

        for (NsfzPerson person : list) {
            boolean found = false;
            for (NsfzPerson nsfzPerson : nsfzPeople) {
                if (person.getNumber() != null && person.getNumber().equals(nsfzPerson.getNumber())) {
                    person.setId(nsfzPerson.getId());
                    person.setAbnormal(0);
                    update.add(person);
                    found = true;
                    break;
                }
            }
            if (!found) {
                insert.add(person);
            }
        }

        if (!insert.isEmpty()){
            saveBatch(insert);
        }
        if (!update.isEmpty()){
            updateBatchById(update);
        }

        if (!delete.isEmpty()){
            for (Long id : delete.stream().map(NsfzPerson::getId).toList()) {
                baseMapper.update(new NsfzPerson(), new UpdateWrapper<NsfzPerson>().lambda().eq(NsfzPerson::getId, id).set(NsfzPerson::getAbnormal, 1));
            }
        }

        recordChange(nsfzPeople,username,"教职工");
    }

    public void recordChange(List<NsfzPerson> nsfzPeople,String username,String type){
        List<NsfzPerson> newNsfzPeople = baseMapper.selectList(new QueryWrapper<NsfzPerson>()
                .lambda()
                .eq(NsfzPerson::getPersonType, type)
        );
        List<NsfzPersonHistory> nsfzPersonHistoryList = new ArrayList<>();
        for (NsfzPerson person : newNsfzPeople) {
            boolean found = false;
            for (NsfzPerson nsfzPerson : nsfzPeople) {
                if (person.getNumber() != null && person.getNumber().equals(nsfzPerson.getNumber())) {
                    List<NsfzPersonHistory> nsfzPersonHistories = nsfzPersonHistoryService.recordChangeV1(nsfzPerson, person, username);
                    if (!nsfzPersonHistories.isEmpty()){
                        nsfzPersonHistoryList.addAll(nsfzPersonHistories);
                    }
                    found = true;
                    break;
                }
            }
            if (!found) {
                List<NsfzPersonHistory> nsfzPersonHistories = nsfzPersonHistoryService.recordChangeV1(null, person, username);
                if (!nsfzPersonHistories.isEmpty()){
                    nsfzPersonHistoryList.addAll(nsfzPersonHistories);
                }
            }
        }

        if (!nsfzPersonHistoryList.isEmpty()){
            huaRunBatchInsertSimpleHelper.processBatchInsert(nsfzPersonHistoryList,1000);
        }
    }

    public Map<Integer, Long> statistics() {
        Map<Integer, Long> stringStringMap=new HashMap<>();
        stringStringMap.put(1,baseMapper.selectCount(new LambdaQueryWrapper<NsfzPerson>().eq(NsfzPerson::getIsDeleted,0)));
        stringStringMap.put(3,baseMapper.selectCount(new LambdaQueryWrapper<NsfzPerson>()
                .eq(NsfzPerson::getIsDeleted,0)
                .isNotNull(NsfzPerson::getAvatar)
        ));
        stringStringMap.put(5,baseMapper.selectCount(new LambdaQueryWrapper<NsfzPerson>()
                .eq(NsfzPerson::getIsDeleted,0)
                .isNotNull(NsfzPerson::getCardNumber)
        ));
        return stringStringMap;
    }

    public NsfzPerson selectByNumber(String number) {
        return baseMapper.selectOne(new LambdaQueryWrapper<NsfzPerson>()
                .eq(NsfzPerson::getNumber, number));
    }

    public void deleteNeedDeleteFace() {
        List<NsfzPerson> existingList = baseMapper.selectList(new QueryWrapper<NsfzPerson>());

        List<String> deleteUuidList = existingList.stream()
                .filter(jsdPerson -> jsdPerson.getAvatar() != null && jsdPerson.getUuid() != null)
                .map(NsfzPerson::getUuid)
                .collect(Collectors.toList());
        if (!deleteUuidList.isEmpty()) {
            // 分批处理，每100人一批
            int batchSize = 10;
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

    public void synPerson(List<PersonListResponse.PersonItem> listBaseResponse) throws IOException {
        List<String> personType = variableService.findByDataId("personType")
                .stream().filter(item -> "1".equals(item.getParamCode2()))
                .map(Variable::getName).toList();
        List<String> issueType = variableService.findByDataId("issueType1")
                .stream().filter(item -> "1".equals(item.getParamCode2()))
                .map(Variable::getCode).toList();


        List<String> idIssue1List = nsfzTreeService.issue1List();

        // 查询数据库中现有的所有数据
        List<NsfzPerson> existingList = baseMapper.selectList(new QueryWrapper<NsfzPerson>()
                .lambda()
                .in(NsfzPerson::getNodeId, idIssue1List)
                .in(NsfzPerson::getPersonType, personType)
                .in(NsfzPerson::getIsDeleted, issueType)
        );

        // 创建现有数据的number映射，便于快速查找
        Map<String, NsfzPerson> existingMap = existingList.stream()
                .collect(Collectors.toMap(
                        NsfzPerson::getNumber,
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
        List<NsfzPerson> toInsert = new ArrayList<>();
        for (NsfzPerson jsdPerson : existingList) {
            if (jsdPerson.getNumber()!=null && !newPersonMap.containsKey(jsdPerson.getNumber())){
                toInsert.add(jsdPerson);
            }
        }

        // 2. 需要更新的数据
        List<PersonListResponse.PersonItem> toUpdate = new ArrayList<>();
        List<NsfzPerson> initUpdate = new ArrayList<>();
        for (NsfzPerson existingPerson : existingList) {
            String number = existingPerson.getNumber();
            if (newPersonMap.containsKey(number)) {
                // 检查数据是否发生变化，如果变化则需要更新
                PersonListResponse.PersonItem newItem = newPersonMap.get(number);
                NsfzPerson updatedPerson = convertToJsdPerson(newItem);
                updatedPerson.setId(existingPerson.getId());
                if (isPersonDataChanged(existingPerson, updatedPerson)) {
                    newItem.setCode( number);
                    newItem.setCardNum(existingPerson.getCardNumber());
                    newItem.setName(existingPerson.getName());
                    if (existingPerson.getAvatar() != null && !existingPerson.getPangGuAvatar().equals(updatedPerson.getPangGuAvatar())) {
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
            for (NsfzPerson jsdPerson : toInsert) {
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
                nsfzRecordService.insertJsd(addPersonResponseBaseResponse);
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

                    nsfzRecordService.deleteJsd(deletePersonResponseBaseResponse);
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
                nsfzRecordService.updateJsd(voidBaseResponse,updatePerson);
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

    private NsfzPerson convertToJsdPerson(PersonListResponse.PersonItem item) {
        NsfzPerson person = new NsfzPerson();
        person.setNumber(item.getCode());
        person.setName(item.getName());
        person.setPangGuAvatar(item.getImageUri());
        person.setUuid(item.getUuid());
        person.setCardNumber(item.getCardNum());
        return person;
    }

    private boolean isPersonDataChanged(NsfzPerson existing, NsfzPerson updated) {
        // 比较关键字段，根据实际业务需求调整
        return !Objects.equals(existing.getName(), updated.getName()) ||
                !Objects.equals(existing.getCardNumber(), updated.getCardNumber()) ||
                (existing.getAvatar()!=null &&  StringUtils.isBlank(updated.getPangGuAvatar())) ||
                !Objects.equals(existing.getPangGuAvatar(), updated.getPangGuAvatar());
    }

    private void initData(List<NsfzPerson> initUpdate) {
        if (initUpdate == null || initUpdate.isEmpty()) {
            return;
        }

        int batchSize = 100;
        List<List<NsfzPerson>> batches = new ArrayList<>();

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

    private void processBatch(List<NsfzPerson> batch) {
        for (NsfzPerson person : batch) {
            if (person.getNumber() != null) {
                UpdateWrapper<NsfzPerson> updateWrapper = new UpdateWrapper<>();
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
        baseMapper.update(new UpdateWrapper<NsfzPerson>().lambda().set(NsfzPerson::getUuid,uuid).eq(NsfzPerson::getId,id));
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateV1(String uuid,Long id,String url) {
        baseMapper.update(new UpdateWrapper<NsfzPerson>().lambda()
                .set(NsfzPerson::getPangGuAvatar,url)
                .set(NsfzPerson::getUuid,uuid).eq(NsfzPerson::getId,id));
    }

    public void upload(NsfzPerson face) throws IOException {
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
        nsfzRecordService.insertJsd(addPersonResponseBaseResponse);
        if (addPersonResponseBaseResponse.getCode()==0 && !addPersonResponseBaseResponse.getData().getSuccesses().isEmpty()){
            face.setUuid(addPersonResponseBaseResponse.getData().getSuccesses().get(0).getUuid());
        }
        baseMapper.update(new UpdateWrapper<NsfzPerson>().lambda().set(NsfzPerson::getUuid,face.getUuid()).eq(NsfzPerson::getId,face.getId()));
    }

    public Object abnormal(PersonSynRequest request) {
        if (StringUtils.isNotBlank(request.getNodeId())) {
            String nodeId = request.getNodeId();
            List<String> nodeList =nsfzTreeService.findNodeList(nodeId);
            if (nodeList.isEmpty()){
                return new Page<>();
            }
            request.setNodeIdList(nodeList);
        }
        if (StringUtils.isNotBlank(request.getPersonType())){
            if ("1".equals(request.getPersonType())){
                request.setPersonType("学生");
            }
            if ("2".equals(request.getPersonType())){
                request.setPersonType("教职工");
            }
        }
        Page<NsfzPerson> vcardinfoPage = baseMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()), new QueryWrapper<NsfzPerson>().lambda()
                .like(StringUtils.isNotBlank(request.getName()), NsfzPerson::getName, request.getName())
                .like(StringUtils.isNotBlank(request.getNumber()), NsfzPerson::getNumber, request.getNumber())
                .eq(StringUtils.isNotBlank(request.getIsDeleted()), NsfzPerson::getIsDeleted, request.getIsDeleted())

                .eq(NsfzPerson::getAbnormal, 1)

                .like(StringUtils.isNotBlank(request.getCardNumber()), NsfzPerson::getCardNumber, request.getCardNumber())
                .like(StringUtils.isNotBlank(request.getPersonType()), NsfzPerson::getPersonType, request.getPersonType())
                .like(StringUtils.isNotBlank(request.getIdCard()), NsfzPerson::getIdCard, request.getIdCard())
                .between(request.getStartTime() != null && request.getEndTime() != null, NsfzPerson::getUpdateTime, request.getStartTime(), request.getEndTime())
                .in(request.getNodeIdList() != null && !request.getNodeIdList().isEmpty(), NsfzPerson::getNodeId, request.getNodeIdList())
        );
        return Transfer.V2(vcardinfoPage);
    }

    public Object leave(LeaveBo request) {
        return baseMapper.update(new UpdateWrapper<NsfzPerson>().lambda()
                .set(NsfzPerson::getIsDeleted, request.getIsDeleted())
                .eq(NsfzPerson::getId, request.getId())
        );
    }

    public Object updateFace(String url, Long id,String  code) {
        int update = baseMapper.update(new UpdateWrapper<NsfzPerson>()
                .lambda()
                .set(NsfzPerson::getAvatar, url.replace(storagePath,"imgs/"))
                .eq(NsfzPerson::getId, id));
        if (update <= 0) {
            throw new RuntimeException("更新人脸记录失败");
        }
        NsfzPerson face = baseMapper.selectById(id);
        return collectService.insertCollectRecord(face,code);
    }

    @Transactional(rollbackFor = Exception.class)
    public Object deleteFace(DeleteFaceRequest delete) {
        List<Long> ids = delete.getIds();
        if (ids.isEmpty()){
            return 0;
        }else {
            return baseMapper.update(new UpdateWrapper<NsfzPerson>()
                    .lambda()
                    .set(NsfzPerson::getAvatar,null)
                    .in(NsfzPerson::getId, ids));
        }
    }

    public List<NsfzPerson> numbers(List<String> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return new ArrayList<>();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<NsfzPerson>()
                .in(NsfzPerson::getNumber, numbers));
    }

    public Integer updateFaceByNumber(BatchVo batchVo) {
        return baseMapper.update(new UpdateWrapper<NsfzPerson>()
                .lambda()
                .set(NsfzPerson::getAvatar, batchVo.getUrl())
                .eq(NsfzPerson::getId, batchVo.getId()));
    }

    public List<NsfzPerson> sql(String sql) {
        final List<NsfzPerson> allStaff = baseMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<NsfzPerson>()
                        .eq(NsfzPerson::getPersonType, "教职工")
        );

        // 在内存中过滤 number != idCard 的记录
        return allStaff.stream()
                .filter(person -> !person.getNumber().equals(person.getIdCard()))
                .collect(java.util.stream.Collectors.toList());
    }
}