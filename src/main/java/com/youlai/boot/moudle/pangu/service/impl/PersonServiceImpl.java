package com.youlai.boot.moudle.pangu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.reflect.TypeToken;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.pangu.mapper.PersonInfoMapper;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.entity.PersonInfo;
import com.youlai.boot.moudle.pangu.model.request.person.*;
import com.youlai.boot.moudle.pangu.model.request.photo.DeletePersonImagesRequest;
import com.youlai.boot.moudle.pangu.model.request.photo.SearchOneToOnePhoto;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.person.AddPersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.DeletePersonResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonDetailResponse;
import com.youlai.boot.moudle.pangu.model.response.person.PersonListResponse;
import com.youlai.boot.moudle.pangu.model.response.photo.DeletePersonImagesResponse;
import com.youlai.boot.moudle.pangu.model.response.photo.SearchOneToOnePhotoResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.syn.jsd.service.JsdRecordService;
import com.youlai.boot.common.util.OkHttpUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.youlai.boot.moudle.pangu.BaseUrl.*;
import static com.youlai.boot.moudle.pangu.model.head.InitHead.authHead;

@Slf4j
@Service
public class PersonServiceImpl extends ServiceImpl<PersonInfoMapper, PersonInfo> implements PersonService {

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private PersonInfoMapper personInfoMapper;

    @Resource
    private JsdRecordService jsdRecordService;

    @Override
    public BaseResponse<FileUploadResponse> faceQuality(MultipartFile file,File file1) throws IOException {
        if (file==null){
            file=convertFileToMultipartFile(file1);
        }
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        MultipartFile finalFile = file;
        ByteArrayResource resource = new ByteArrayResource(finalFile.getBytes()) {
            @NotNull
            @Override
            public String getFilename() {
                return finalFile.getOriginalFilename();
            }
        };
        form.add("file", resource);
        HttpHeaders headers = new HttpHeaders();
        headers.setAll(authHead(null, "/v1/api/person/uploadImage"));
        headers.add("Content-Type", "multipart/form-data");
        HttpEntity<MultiValueMap<String, Object>> files = new HttpEntity<>(form, headers);
        ResponseEntity<BaseResponse<FileUploadResponse>> response = restTemplate.exchange(
                PANGU_URL_V1,
                HttpMethod.POST,
                files,
                new ParameterizedTypeReference<>() {
                });
        BaseResponse<FileUploadResponse> body = response.getBody();
        return body;
    }

    @Override
    public BaseResponse<FileUploadResponse> faceToFace(MultipartFile file, MultipartFile file1) throws IOException {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        MultipartFile finalFile = file;
        ByteArrayResource resource = new ByteArrayResource(finalFile.getBytes()) {
            @NotNull
            @Override
            public String getFilename() {
                return finalFile.getOriginalFilename();
            }
        };
        form.add("file", resource);
        HttpHeaders headers = new HttpHeaders();
        headers.setAll(authHead(null, "/v1/api/person/uploadImage"));
        headers.add("Content-Type", "multipart/form-data");
        HttpEntity<MultiValueMap<String, Object>> files = new HttpEntity<>(form, headers);
        ResponseEntity<BaseResponse<FileUploadResponse>> response = restTemplate.exchange(
                PANGU_URL_V1,
                HttpMethod.POST,
                files,
                new ParameterizedTypeReference<>() {
                });
        BaseResponse<FileUploadResponse> body = response.getBody();
        return body;
    }

    @Override
    public BaseResponse<SearchOneToOnePhotoResponse> searchOneToOnePhoto(String image1, String image2) {
        SearchOneToOnePhoto searchOneToOnePhoto = new SearchOneToOnePhoto(image1, image2);
        HttpHeaders headers = new HttpHeaders();
        headers.setAll(authHead(searchOneToOnePhoto, "/v1/api/photo/searchOneToOnePhoto"));
        headers.add("Content-Type", "application/json");
        HttpEntity<SearchOneToOnePhoto> httpEntity = new HttpEntity<>(searchOneToOnePhoto, headers);
        ResponseEntity<BaseResponse<SearchOneToOnePhotoResponse>> response = restTemplate.exchange(
                PANGU_URL_V2,
                HttpMethod.POST,
                httpEntity,
                new ParameterizedTypeReference<>() {
                });
        BaseResponse<SearchOneToOnePhotoResponse> body = response.getBody();
        log.info("人脸比对:{}",body);
        if (body.getCode()!=0){
            throw new RuntimeException(body.getMsg());
        }
        return body;
    }

    @Override
    public BaseResponse<AddPersonResponse> addPerson(List<PersonRequest> basePersonRequests) {
        PersonBatchAddRequest request=new PersonBatchAddRequest();
        request.setPersonList(basePersonRequests);
        BaseResponse<AddPersonResponse> response;
        try {
            response = OkHttpUtil.sendPostJson(PANGU_URL_V3, request, authHead(request, "/v1/api/person/batchAdd"),
                    null, new TypeToken<BaseResponse<AddPersonResponse>>() {}.getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (response.getCode() != 0) {
            throw new RuntimeException(response.getMsg());
        }
        return response;
    }

    @Override
    public BaseResponse<PersonListResponse> personList(PersonListRequest basePersonRequests) {
        BaseResponse<PersonListResponse> response;
        try {
            response = OkHttpUtil.sendPostJson(PANGU_URL_V4,basePersonRequests,authHead(basePersonRequests, "/v1/api/person/list"),
                    null,new TypeToken<BaseResponse<PersonListResponse>>() {}.getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (response.getCode()!=0){
            throw new RuntimeException(response.getMsg());
        }
        return response;
    }

    public List<PersonListResponse.PersonItem> personListAll() {
        List<PersonListResponse.PersonItem> allData = new ArrayList<>();
        int pageNum = 1;
        int pageSize = 100;
        boolean hasMoreData = true;

        while (hasMoreData) {
            PersonListRequest request = new PersonListRequest();
            request.setPageNum(pageNum);
            request.setPageSize(pageSize);

            BaseResponse<PersonListResponse> response = null;
            int retryCount = 0;
            int maxRetries = 5; // 最大重试次数
            boolean requestSuccess = false;

            while (!requestSuccess) {
                try {
                    response = OkHttpUtil.sendPostJson(PANGU_URL_V4, request, authHead(request, "/v1/api/person/list"),
                            null, new TypeToken<BaseResponse<PersonListResponse>>() {}.getType());
                    requestSuccess = true; // 请求成功，跳出重试循环
                } catch (IOException e) {
                    retryCount++;
                    log.warn("获取人员列表第{}页失败，已重试{}次，错误信息: {}", pageNum, retryCount, e.getMessage());

                    if (retryCount >= maxRetries) {
                        log.error("获取人员列表第{}页失败，已达到最大重试次数{}", pageNum, maxRetries);
                        throw new RuntimeException("获取人员列表失败: " + e.getMessage(), e);
                    }

                    // 等待一段时间后重试，避免过于频繁的请求
                    try {
                        Thread.sleep(1000L * retryCount); // 递增等待时间
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("线程被中断", ie);
                    }
                }
            }

            if (response != null && response.getCode() != 0) {
                throw new RuntimeException(response.getMsg());
            }

            PersonListResponse personListResponse = response != null ? response.getData() : null;
            if (personListResponse != null && personListResponse.getList() != null) {
                allData.addAll(personListResponse.getList());

                // 判断是否还有更多数据
                int total = personListResponse.getTotal();
                if (allData.size() >= total) {
                    hasMoreData = false;
                } else {
                    pageNum++;
                }
            } else {
                hasMoreData = false;
            }
        }
        return allData;
    }



    @Override
    public BaseResponse<Object> updatePerson(UpdatePerson request) {
        BaseResponse<Object> response;
        try {
            response = OkHttpUtil.sendPostJson(PANGU_URL_V5, request, authHead(request, "/v1/api/person/update"),
                    null, new TypeToken<BaseResponse<Object>>() {}.getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return response;
    }

    @Override
    public BaseResponse<PersonDetailResponse> detail(PersonDetailRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAll(authHead(request, "/v1/api/person/query"));
        headers.add("Content-Type", "application/json");
        HttpEntity<PersonDetailRequest> httpEntity = new HttpEntity<>(request, headers);
        ResponseEntity<BaseResponse<PersonDetailResponse>> response = restTemplate.exchange(
                PANGU_URL_V6,
                HttpMethod.POST,
                httpEntity,
                new ParameterizedTypeReference<>() {
                });
        BaseResponse<PersonDetailResponse> body = response.getBody();
        if (body.getCode()!=0){
            throw new RuntimeException(body.getMsg());
        }
        return body;
    }

    @Override
    public BaseResponse<CountResponse> count(CountRequest request) {
        BaseResponse<CountResponse> response;
        try {
            response = OkHttpUtil.sendPostJson(PANGU_URL_V8, request, authHead(request, "/v1/api/person/count"),
                    null, new TypeToken<BaseResponse<CountResponse>>() {}.getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (response.getCode() != 0) {
            throw new RuntimeException(response.getMsg());
        }
        return response;
    }

    @Override
    public BaseResponse<DeletePersonResponse> deletePerson(DeletePersonRequest request) {
        BaseResponse<DeletePersonResponse> response = null;
        try {
            response = OkHttpUtil.sendPostJson(PANGU_URL_V7, request, authHead(request, "/v1/api/person/batchDelete"),
                    null, new TypeToken<BaseResponse<DeletePersonResponse>>() {}.getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return response;
    }

    @Override
    public BaseResponse<DeletePersonImagesResponse> deletePersonAvatar(DeletePersonImagesRequest request) {
        BaseResponse<DeletePersonImagesResponse> response = null;
        try {
            response = OkHttpUtil.sendPostJson(PANGU_URL_V9, request, authHead(request, "/v1/api/feature/delete/personImages"),
                    null, new TypeToken<BaseResponse<DeletePersonImagesResponse>>() {}.getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return response;
    }

    @Override
    public void handle(List<String> allNumber,List<Face> all) {
        List<PersonInfo> personInfos = personInfoMapper.selectList(new QueryWrapper<>());

        Set<String> existingNumbers = personInfos.stream()
                .map(PersonInfo::getNumber)
                .collect(Collectors.toSet());

        Set<String> inputNumbers = new HashSet<>(allNumber);

        Set<String> toDelete = new HashSet<>(existingNumbers);
        toDelete.removeAll(inputNumbers);

        Set<String> toAdd = new HashSet<>(inputNumbers);
        toAdd.removeAll(existingNumbers);

        // 执行删除操作
        if (!toDelete.isEmpty()) {
            List<PersonInfo> personInfos1 = personInfoMapper.selectList(new QueryWrapper<PersonInfo>().lambda().in(PersonInfo::getNumber, toDelete));

            // 按每批100个UUID进行分组处理
            List<List<PersonInfo>> partitionedPersonInfos = new ArrayList<>();
            for (int i = 0; i < personInfos1.size(); i += 100) {
                int end = Math.min(i + 100, personInfos1.size());
                partitionedPersonInfos.add(personInfos1.subList(i, end));
            }

            // 分批执行删除操作
            for (List<PersonInfo> batch : partitionedPersonInfos) {
                DeletePersonRequest personRequest = new DeletePersonRequest();
                personRequest.setUuidList(batch.stream().map(PersonInfo::getUuid).toList());
                BaseResponse<DeletePersonResponse> personDetailResponseBaseResponse = deletePerson(personRequest);
                jsdRecordService.insertRecord(batch,personDetailResponseBaseResponse,all);

            }
            personInfoMapper.delete(new QueryWrapper<PersonInfo>()
                    .lambda()
                    .in(PersonInfo::getNumber, toDelete));
        }

        // 执行新增操作
        if (!toAdd.isEmpty()) {
            List<PersonInfo> newPersonInfos = new ArrayList<>();
            for (String number : toAdd) {
                PersonInfo personInfo = new PersonInfo();
                personInfo.setNumber(number);
                // 可以根据需要设置其他默认值
                newPersonInfos.add(personInfo);
            }
            // 批量插入新记录
            saveBatch(newPersonInfos);
        }

    }

    /**
     * 将File类型转换为MultipartFile类型的文件，便于上传
     * @param file
     * @return
     * @throws IOException
     */
    public static MultipartFile convertFileToMultipartFile(File file) throws IOException {
        byte[] fileBytes = FileUtils.readFileToByteArray(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                null, fileBytes);
        return multipartFile;
    }
}
