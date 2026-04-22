package com.youlai.boot.moudle.ws.Service;

import com.alibaba.fastjson.JSON;
import com.youlai.boot.common.util.RedisUtil;
import com.youlai.boot.core.netty.SendMessage;
import com.youlai.boot.moudle.collect.service.CollectService;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import com.youlai.boot.moudle.ws.model.BatchVo;
import com.youlai.boot.moudle.ws.model.FaceImportRequest;
import com.youlai.boot.moudle.ws.model.euem.State;
import com.youlai.boot.moudle.ws.model.request.UploadInfoRequest;
import com.youlai.boot.moudle.ws.model.response.UploadInfoResponse;
import com.youlai.boot.security.util.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MessageService {

    @Resource
    private NsfzPersonService nsfzPersonService;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private CollectService collectService;

    @Resource
    private PersonService personService;

    @Resource
    private VariableService variableService;

    @Value("${oss.local.storage-path}")
    private String storagePath;


    public void getMessage(Object message, String uid) {
        if (message == null || uid == null) {
            log.info("getMessage方法收到空参数，message: {}, uid: {}", message, uid);
            return;
        }
        try {
            String messageJson = JSON.toJSONString(message);
            log.info("发送消息=========={}给用户{}", messageJson, uid);
            SendMessage.sendMessage(messageJson, uid);
        } catch (Exception e) {
            log.info("发送消息失败，uid: {}", uid, e);
        }
    }

    public Object handleFiles(List< String> files,String uid){
        log.info("收到文件列表总数：{}", files.size());
        Long userId = SecurityUtils.getUserId();
        List<BatchVo> batchVoList = new ArrayList<>();
        List<Variable> issuanceTypeList = variableService.findByDataId("qualityJudge");
        List<Variable> jsdTreeType = variableService.findByDataId("personType");
        AtomicInteger index = new AtomicInteger(1);
        files.parallelStream().forEach(n -> {
            batchVoList.add(new BatchVo(getFileName(n), n, index.getAndIncrement(),storagePath,n));
        });
        List<NsfzPerson> list=nsfzPersonService.numbers(batchVoList.parallelStream().map(BatchVo::getNumber).toList());
        batchVoList.parallelStream().forEach(batchVo -> {
            List<NsfzPerson> faceList = list.parallelStream().filter(item -> item.getNumber().equals(batchVo.getNumber())).toList();
            if (faceList.size() == 1){
                NsfzPerson face = faceList.get(0);
                batchVo.setIdCard(face.getIdCard());
                batchVo.setName(face.getName());

                Optional<Variable> variableOptional = jsdTreeType.stream()
                        .filter(item -> item.getName().equals(face.getPersonType()))
                        .findFirst();

                if (variableOptional.isPresent()) {
                    batchVo.setType(variableOptional.get().getName());
                } else {
                    log.warn("未找到匹配的类型，face.getType(): {}, 将使用默认值", face.getPersonType());
                }
                batchVo.setMobile(face.getMobile());
                batchVo.setId(face.getId());
            }
        });

        redisUtil.set(userId+":"+uid, JSON.toJSONString(batchVoList));
        new Thread(() -> {
            try {
                AtomicInteger pass = new AtomicInteger(0);

                List<FaceImportRequest.Type> typesList = list.stream()
                        .collect(Collectors.groupingBy(NsfzPerson::getPersonType, Collectors.counting()))
                        .entrySet()
                        .stream()
                        .map(entry -> {
                            FaceImportRequest.Type types = new FaceImportRequest.Type();
                            types.setType(entry.getKey());
                            types.setCount(entry.getValue().intValue());
                            return types;
                        })
                        .toList();

                for (BatchVo batchVo : batchVoList) {
                    String reason=null;
                    log.info("处理文件信息：{}", batchVo);
                    if (!issuanceTypeList.stream().filter(item -> "1".equals(item.getCode())).toList().isEmpty()){
                        BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse = personService.faceQuality(null, new File(batchVo.getUrl().replace("imgs/", storagePath)));
                        log.info("处理文件结果：{}", fileUploadResponseBaseResponse);
                        if (fileUploadResponseBaseResponse.getCode()!=0){
                            batchVo.setState(State.getByCode(4));
                            reason=fileUploadResponseBaseResponse.getMsg();
                        }else {
                            Integer integer = nsfzPersonService.updateFaceByNumber(batchVo);
                            if (integer > 0) {
                                pass.incrementAndGet();
                                batchVo.setState(State.getByCode(3));
                                collectService.insertCollect(batchVo);
                                typesList.stream()
                                        .filter(type -> false)
                                        .findFirst()
                                        .ifPresent(type -> type.setCount(type.getCount() + 1));
                            }else {
                                batchVo.setState(State.getByCode(4));
                            }
                        }
                    }else {
                        Integer integer = nsfzPersonService.updateFaceByNumber(batchVo);
                        if (integer > 0) {
                            pass.incrementAndGet();
                            batchVo.setState(State.getByCode(3));
                            collectService.insertCollect(batchVo);
                            typesList.stream()
                                    .filter(type -> false)
                                    .findFirst()
                                    .ifPresent(type -> type.setCount(type.getCount() + 1));
                        }else {
                            batchVo.setState(State.getByCode(4));
                        }
                    }

                    getMessage(new FaceImportRequest(batchVo.getBatch(), batchVoList.size(), batchVoList.size(),
                                    pass.get(), typesList ,batchVo.getState() ,reason,files.size()),
                            uid);
                    redisUtil.set(userId+":"+uid, JSON.toJSONString(batchVoList));
                }
            }catch (Exception e){
                e.printStackTrace();
            }finally {
                redisUtil.set(userId + ":over",1);
            }
        }).start();

        return new UploadInfoResponse((long) batchVoList.size(),paginateList(batchVoList, 1, 10));

    }

    private String getFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        int lastSeparatorIndex = filePath.lastIndexOf(File.separator);
        String fileNameWithExtension;
        if (lastSeparatorIndex != -1) {
            fileNameWithExtension = filePath.substring(lastSeparatorIndex + 1);
        } else {
            fileNameWithExtension = filePath;
        }
        int lastDotIndex = fileNameWithExtension.lastIndexOf(".");
        if (lastDotIndex != -1) {
            return fileNameWithExtension.substring(0, lastDotIndex);
        }
        return fileNameWithExtension;
    }

    public Object uploadInfo(UploadInfoRequest request) {
        Long userId = SecurityUtils.getUserId();
        String object = (String)redisUtil.get(userId+":"+request.getUid());
        List<BatchVo> batchVoList = JSON.parseArray(object, BatchVo.class);
        if (batchVoList==null){
            return new UploadInfoResponse(0L,null);
        }
        return new UploadInfoResponse((long) batchVoList.size(),paginateList(batchVoList, request.getPageNum(), request.getPageSize()));
    }

    private List<BatchVo> paginateList(List<BatchVo> list, int pageNum, int pageSize) {
        int totalSize = list.size();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalSize);

        if (startIndex >= totalSize) {
            return Collections.emptyList(); // 超出范围返回空列表
        }

        return list.subList(startIndex, endIndex);
    }
}
