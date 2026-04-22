package com.youlai.boot.moudle.syn.nsfz.controller.xz;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.face.model.request.CalibrationRequest;
import com.youlai.boot.moudle.face.model.request.IssueRequest;
import com.youlai.boot.moudle.face.model.response.IssuePersonDetail;
import com.youlai.boot.moudle.face.model.response.StatisticsResponse;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.request.person.*;
import com.youlai.boot.moudle.pangu.model.request.photo.DeletePersonImagesRequest;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonListResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzTree;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.model.model.RuleDto;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.service.xz.NsfzIssueService;
import com.youlai.boot.moudle.syn.nsfz.service.xz.NsfzRecordService;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Tag(name = "下发")
@RestController
@RequestMapping("/api/v1/nsfz/issue")
public class NsfzIssueController {

    @Resource
    private NsfzIssueService nsfzIssueService;

    @Resource
    private PersonService personService;

    @Resource
    private NsfzRecordService nsfzRecordService;

    @Resource
    private NsfzPersonService nsfzPersonService;

    @Resource
    private Redisson redisson;

    @Resource
    private NsfzTreeService nsfzTreeService;

    @PostMapping("/list")
    public Result<Object> list(@RequestBody IssueRequest request) {
        return Result.success(nsfzIssueService.page(request));
    }

    @PostMapping("/calibration")
    public Result<Object> calibration(@RequestBody CalibrationRequest request) throws IOException {
        if (request.getIsAll()) {
            // 使用分布式锁防止重复执行
            String lockKey = "nsfz:calibration:all";
            RLock lock = redisson.getLock(lockKey);
            try {
                // 尝试获取锁，等待1秒，持有300秒
                if (lock.tryLock(1, TimeUnit.SECONDS)) {
                    // 异步执行全量同步
                    CompletableFuture.runAsync(() -> {
                        try {
                            List<PersonListResponse.PersonItem> listBaseResponse = personService.personListAll();
                            nsfzPersonService.deleteNeedDeleteFace();
                            nsfzPersonService.synPerson(listBaseResponse);
                        } catch (Exception e) {
                            log.error("全量同步异常", e);
                        }
                    });
                    return Result.success("全量同步任务已启动");
                } else {
                    return Result.failed("同步任务已在执行中，请稍后再试");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Result.failed("请求被中断");
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }else {
            NsfzPerson face = nsfzPersonService.selectByNumber(request.getNumber());
            BaseResponse<PersonListResponse> listBaseResponse = personService.personList(new PersonListRequest(request.getNumber()));
            PersonListResponse data = listBaseResponse.getData();
            if (data.getTotal()==1){
                List<PersonListResponse.PersonItem> list = data.getList();
                PersonListResponse.PersonItem personItem = list.get(0);

                //查看人脸库是否有
                if (face==null){
                    BaseResponse<DeletePersonResponse> detail = personService.deletePerson(new DeletePersonRequest(Collections.singletonList(personItem.getUuid())));
                    if (detail.getData().getSuccesses().isEmpty()){
                        return Result.failed("删除盘古数据异常，请联系管理员");
                    }
                }else {
                    if (face.getAvatar()==null){
                        UpdatePerson updatePerson = new UpdatePerson();
                        updatePerson.setUuid(personItem.getUuid());
                        updatePerson.setCardNum(face.getCardNumber());
                        updatePerson.setName(face.getName());
                        BaseResponse<Object> objectBaseResponse = personService.updatePerson(updatePerson);
                        if (StringUtils.isNotBlank(face.getUuid())){
                            DeletePersonImagesRequest deletePersonImagesRequest = new DeletePersonImagesRequest();
                            deletePersonImagesRequest.setUuidList(Collections.singletonList(face.getUuid()));
                            personService.deletePersonAvatar(deletePersonImagesRequest);
                        }
                        nsfzRecordService.insertRecordV1(face,2,objectBaseResponse);
                        nsfzPersonService.updateV1(personItem.getUuid(),face.getId());
                    }else {
                        String avatarPath = face.getAvatar().replace("http://172.21.0.213/prod-api", "");
                        BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse = personService.faceQuality(null,new File(avatarPath));
                        if (fileUploadResponseBaseResponse.getCode()!=0){
                            return Result.failed(fileUploadResponseBaseResponse.getMsg());
                        }
                        log.info("人脸质量检测结果：{}",fileUploadResponseBaseResponse.getMsg());
                        nsfzRecordService.insertRecordV2(face,1,fileUploadResponseBaseResponse);
                        UpdatePerson updatePerson = new UpdatePerson();
                        updatePerson.setUuid(personItem.getUuid());
                        updatePerson.setCardNum(face.getCardNumber());
                        updatePerson.setName(face.getName());
                        updatePerson.setImageUri(fileUploadResponseBaseResponse.getData().getUri());
                        BaseResponse<Object> objectBaseResponse = personService.updatePerson(updatePerson);
                        nsfzRecordService.insertRecordV1(face,1,objectBaseResponse);
                        nsfzPersonService.updateV1(personItem.getUuid(),face.getId(),fileUploadResponseBaseResponse.getData().getUri());
                        log.info("更新盘古数据成功");
                    }
                }
            }else if (data.getTotal()==0){
                nsfzPersonService.upload(face);
            }else {
                return Result.failed("盘古数据异常，请联系管理员");
            }
        }
        return Result.success();
    }

    @PostMapping("/statistics")
    public Result<Object> statistics() {
        Map<Integer, StatisticsResponse> map=new HashMap<>();
        Map<Integer, Long> stringStringMap=nsfzPersonService.statistics();
        BaseResponse<CountResponse> count = personService.count(new CountRequest());
        CountResponse data = count.getData();

        map.put(1,new StatisticsResponse(stringStringMap.get(1),"应下发人数"));

        map.put(2,new StatisticsResponse((long)data.getPersonTotalNum(),"已下发人数"));

        map.put(3,new StatisticsResponse(stringStringMap.get(3),"应下发人脸"));

        map.put(4,new StatisticsResponse((long)data.getPersonFaceNum(),"已下发人脸"));

        map.put(5,new StatisticsResponse(stringStringMap.get(5),"应下发卡号"));

        map.put(6,new StatisticsResponse((long)data.getCardNum(),"已下发卡号"));

        return Result.success(map);
    }

    @PostMapping("/detail")
    public Result<Object> detail(@RequestBody CalibrationRequest request) {
        NsfzPerson face = nsfzPersonService.selectByNumber(request.getNumber());
        IssuePersonDetail issuePersonDetail = new IssuePersonDetail();
        issuePersonDetail.setAvatar(face.getAvatar());
        issuePersonDetail.setNumber(face.getNumber());
        issuePersonDetail.setName(face.getName());
        issuePersonDetail.setCardNumber(face.getCardNumber());
        BaseResponse<PersonListResponse> detail = personService.personList(new PersonListRequest(request.getNumber()));
        if (detail != null && detail.getData() != null && detail.getData().getList() != null && !detail.getData().getList().isEmpty()) {
            PersonListResponse.PersonItem firstPerson = detail.getData().getList().get(0);
            issuePersonDetail.setPangguPic(firstPerson.getImageUri());
            issuePersonDetail.setPangguName(firstPerson.getName());
            issuePersonDetail.setPangguNumber(firstPerson.getCode());
            issuePersonDetail.setPangguCardNumber(firstPerson.getCardNum());
        }
        return Result.success(issuePersonDetail);
    }


    @PostMapping("/rule/save")
    public Result<Object> rule(@RequestBody List<String> request) {
        nsfzTreeService.update(new UpdateWrapper<NsfzTree>()
                .lambda()
                .set(NsfzTree::getIssue1, null)
                .in(NsfzTree::getUid, request)
        );
        return Result.success(nsfzTreeService.update(new UpdateWrapper<NsfzTree>()
                .lambda()
                .set(NsfzTree::getIssue1, 1)
                .in(NsfzTree::getUid, request)
        ));
    }
}

