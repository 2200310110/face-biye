package com.youlai.boot.moudle.forward.controller;

import com.youlai.boot.common.util.Base64Utils;
import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.model.response.photo.SearchOneToOnePhotoResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.pangu.util.FileUtil;
import com.youlai.boot.platform.file.service.FileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Tag(name = "人脸信息")
@RestController
@RequestMapping("/api/v1/interface")
public class InterfaceController {

    @Resource
    private PersonService personService;

    @Resource
    private FileService fileService;


    @PostMapping("/faceComparison")
    public Result<Object> uploadFile(
            @RequestPart(value = "file") MultipartFile file,
            @RequestPart(value = "file1",required = false) MultipartFile file1) throws IOException {
        //查看人脸的质量
        BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse = personService.faceQuality(file,null);
        log.info("人脸质量检测结果：{}",fileUploadResponseBaseResponse);
        if (fileUploadResponseBaseResponse.getData()==null){
            return Result.failed(fileUploadResponseBaseResponse.getMsg());
        }
        BaseResponse<SearchOneToOnePhotoResponse> searchOneToOnePhotoResponseBaseResponse = personService.searchOneToOnePhoto(Base64Utils.convertToBase64(file), Base64Utils.convertToBase64(file1));
        return Result.success(searchOneToOnePhotoResponseBaseResponse.getData().getScore());
    }

    @PostMapping("/qualityInspection")
    public Result<Object> uploadFile(
            @RequestPart(value = "file") MultipartFile file) throws IOException {
        BaseResponse<FileUploadResponse> qualityInspection = personService.faceQuality(file,null);
        return Result.success(qualityInspection);
    }

    @PostMapping("/faceToFace")
    public Result<Object> faceToFace(
            @RequestPart(value = "file") MultipartFile file,
            @RequestPart(value = "file1",required = false) MultipartFile file1) throws IOException {
        BaseResponse<SearchOneToOnePhotoResponse> qualityInspection = personService.searchOneToOnePhoto(FileUtil.multipartFileToBase64( file), FileUtil.multipartFileToBase64(file1));
        return Result.success(qualityInspection.getData().getScore());
    }
}
