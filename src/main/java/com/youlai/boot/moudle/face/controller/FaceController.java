//package com.youlai.boot.moudle.face.controller;
//
//import cn.idev.excel.EasyExcel;
//import com.youlai.boot.core.web.Result;
//import com.youlai.boot.moudle.face.model.response.FaceListResponse;
//import com.youlai.boot.moudle.face.service.impl.FaceService;
//import com.youlai.boot.moudle.face.model.request.AddFaceRequest;
//import com.youlai.boot.moudle.face.model.request.DeleteFaceRequest;
//import com.youlai.boot.moudle.face.model.request.FaceListRequest;
//import com.youlai.boot.moudle.face.model.request.UpdateFaceRequest;
//import com.youlai.boot.platform.file.model.FileInfo;
//import com.youlai.boot.platform.file.service.FileService;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.annotation.Resource;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.net.URLEncoder;
//import java.nio.charset.StandardCharsets;
//import java.util.List;
//
///**
// * @Author fengyp5@asiainfo.com
// * @Date 2025/11/25 13:10
// */
//@Tag(name = "人脸信息")
//@RestController
//@RequestMapping("/api/v1/face")
//public class FaceController {
//
//    @Resource
//    private FaceService faceService;
//
//    @Resource
//    private FileService fileService;
//
//    @PostMapping("/list")
//    public Result<Object> list(@RequestBody FaceListRequest query) {
//        return Result.success(faceService.page(query));
//    }
//
//    @PostMapping("/add")
//    public Result<Object> add(@RequestBody AddFaceRequest add) {
//        return Result.success(faceService.add(add));
//    }
//
//    @PostMapping("/update")
//    public Result<Object> update(@RequestBody UpdateFaceRequest update) {
//        return Result.success(faceService.update(update));
//    }
//
//    @PostMapping("/delete")
//    public Result<Object> delete(@RequestBody DeleteFaceRequest delete) {
//        return Result.success(faceService.delete(delete));
//    }
//
//    @PostMapping("/deleteFace")
//    public Result<Object> deleteFace(@RequestBody DeleteFaceRequest delete) {
//        return Result.success(faceService.deleteFace(delete));
//    }
//
//    @PostMapping("/updateFace")
//    public Result<Object> updateFace(@RequestBody UpdateFaceRequest update) {
//        return Result.success(faceService.updateFace(update));
//    }
//
//    @PostMapping("/updateFaceV1")
//    public Result<Object> updateFaceV1(@RequestPart(value = "file1",required = false) MultipartFile file1,Long id) {
//        if (id==null){
//            throw new RuntimeException("id不能为空");
//        }
//        if (file1==null){
//            throw new RuntimeException("请上传文件");
//        }
//        FileInfo fileInfo = fileService.uploadFile(file1);
//        return Result.success(faceService.updateFaceV1(fileInfo.getUrl(), id));
//    }
//
//    @PostMapping("/export")
//    public void exportUsers(@RequestBody FaceListRequest query, HttpServletResponse response) throws IOException {
//        String fileName = "用户列表.xlsx";
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
//        List<FaceListResponse> exportUserList = faceService.list(query);
//        EasyExcel.write(response.getOutputStream(), FaceListResponse.class).sheet("用户列表")
//                .doWrite(exportUserList);
//    }
//}
