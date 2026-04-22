package com.youlai.boot.moudle.syn.nsfz.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.collect.model.CollectType;
import com.youlai.boot.moudle.face.model.request.DeleteFaceRequest;
import com.youlai.boot.moudle.face.service.impl.FaceService;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.response.file.FileUploadResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.syn.jsd.model.request.PersonSynRequest;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import com.youlai.boot.platform.file.model.FileInfo;
import com.youlai.boot.platform.file.service.FileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:10
 */
@Tag(name = "人脸信息")
@RestController
@RequestMapping("/api/v1/face")
public class NsfzFaceController {

    @Resource
    private FaceService faceService;

    @Resource
    private FileService fileService;

    @Resource
    private NsfzPersonService nsfzPersonService;

    @Resource
    private PersonService personService;


    @PostMapping("/list")
    public Result<Object> personSyn(@RequestBody PersonSynRequest request) {
        return Result.success(nsfzPersonService.personSyn(request));
    }

    @PostMapping("/importFce")
    public Result<Object> importFce(@RequestParam(value = "file",required = false) MultipartFile file1,Long id) throws IOException {
        long fileSize = file1.getSize();
        long maxSize = 2 * 1024 * 1024;
        if (fileSize > maxSize) {
            return Result.failed(String.format("文件大小 %.2fMB 超过2MB限制", fileSize / (1024.0 * 1024.0)));
        }
        FileInfo fileInfo = fileService.uploadFile(file1);
        BaseResponse<FileUploadResponse> fileUploadResponseBaseResponse = personService.faceQuality(file1,null);
        if (fileUploadResponseBaseResponse.getData()==null){
            throw new RuntimeException(fileUploadResponseBaseResponse.getMsg());
        }
        return Result.success(nsfzPersonService.updateFace(fileInfo.getUrl(), id,CollectType.BACKEND_UPLOAD.getCode()));
    }

    @PostMapping("/updateFace")
    public Result<Object> updateFace(@RequestParam(value = "file1",required = false) MultipartFile file1,Long id) {
        long fileSize = file1.getSize();
        long maxSize = 2 * 1024 * 1024;
        if (fileSize > maxSize) {
            return Result.failed(String.format("文件大小 %.2fMB 超过2MB限制", fileSize / (1024.0 * 1024.0)));
        }
        FileInfo fileInfo = fileService.uploadFile(file1);
        return Result.success(nsfzPersonService.updateFace(fileInfo.getUrl(), id, CollectType.BACKEND_REPLACE.getCode()));
    }

    @PostMapping("/deleteFace")
    public Result<Object> deleteFace(@RequestBody DeleteFaceRequest delete) {
        return Result.success(nsfzPersonService.deleteFace(delete));
    }

}
