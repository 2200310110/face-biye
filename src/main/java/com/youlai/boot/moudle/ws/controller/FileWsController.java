package com.youlai.boot.moudle.ws.controller;

import com.youlai.boot.common.util.RedisUtil;
import com.youlai.boot.common.util.ZipUtils;
import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.ws.Service.MessageService;
import com.youlai.boot.moudle.ws.model.request.UploadInfoRequest;
import com.youlai.boot.moudle.ws.model.response.CheckResponse;
import com.youlai.boot.security.util.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Tag(name = "上传文件，ws连接")
@RestController
@RequestMapping("/api/v1/ws/file")
@Slf4j
public class FileWsController {

    @Value("${oss.local.storage-path}")
    private String storagePath;

    @Resource
    private MessageService messageService;

    @Resource
    private RedisUtil redisUtil;

    @PostMapping("")
    public Result<Object> uploadFile(@RequestPart(value = "file") MultipartFile file,String uid) {
        if (file.isEmpty()) {
            return Result.failed("文件不能为空");
        }
        Long userId = SecurityUtils.getUserId();
        Object object = redisUtil.get(userId + ":over");
        if (object!=null && object.toString().equals("0")){
            throw new RuntimeException("请等待上次任务完成");
        }
        try {
            redisUtil.set(userId + ":over",0);
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            if (".zip".equals(fileExtension)) {
                log.info("上传的是ZIP文件: {}", originalFilename);
                List<String> imageUrls = ZipUtils.unzipAndGetImageUrls(saveFile(file));
                return Result.success(messageService.handleFiles(imageUrls, uid));
            } else if (Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".bmp").contains(fileExtension)) {
                log.info("上传的是图片文件: {}", originalFilename);
            }
        }catch (Exception e){
            redisUtil.set(userId + ":over",1);
        }
        return Result.success();
    }

    @PostMapping("/uploadInfo")
    public Result<Object> uploadInfo(@RequestBody UploadInfoRequest request) {
        return Result.success(messageService.uploadInfo(request));
    }

    @PostMapping("/check")
    public Result<Object> check() {
        Long userId = SecurityUtils.getUserId();
        Set<String> keys = redisUtil.keys(userId + ":*");
        Object object = redisUtil.get(userId + ":over");
        if (!keys.isEmpty()){
            return Result.success(new CheckResponse(keys,object.toString()));
        }
        return Result.success(new CheckResponse(null));
    }

    private String saveFile(MultipartFile file) {
        try {
            final String ZIP_DIR_NAME = "zip";
            Path directoryPath = Paths.get(storagePath, ZIP_DIR_NAME);
            File directory = directoryPath.toFile();
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                    log.error("无法创建目录: {}", directoryPath.toString());
                    throw new RuntimeException("文件保存失败：无法创建目录");
                }
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename.isEmpty()) {
                throw new RuntimeException("文件名不能为空");
            }
            String cleanFilename = originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
            String fileName = System.currentTimeMillis() + "_" + cleanFilename;
            Path filePath = Paths.get(storagePath, ZIP_DIR_NAME, fileName);
            File dest = filePath.toFile();
            file.transferTo(dest);
            return filePath.toString();
        } catch (IOException e) {
            log.error("文件保存失败，文件名: {}, 错误信息: {}",
                    file.getOriginalFilename(), e.getMessage(), e);
            throw new RuntimeException("文件保存失败");
        }
    }

}
