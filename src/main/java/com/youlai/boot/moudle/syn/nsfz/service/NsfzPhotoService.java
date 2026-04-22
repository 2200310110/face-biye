package com.youlai.boot.moudle.syn.nsfz.service;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.google.gson.reflect.TypeToken;
import com.youlai.boot.common.util.OkHttpUtil;
import com.youlai.boot.moudle.syn.jsd.api.param.response.CommonResp;
import com.youlai.boot.moudle.syn.jsd.api.param.response.PhotoResponse;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NsfzPhotoService {

    @Resource
    private NsfzPersonService nsfzPersonService;


    @Value("${oss.local.storage-path}")
    private String storagePath;

    private static final String v33 ="http://172.21.0.213/fapi/face/get/photo";

    public void updateAvatarToPersonList(List<NsfzPerson> jsdPersonList) throws IOException {
        List<NsfzPerson> update = new ArrayList<>();
        if (jsdPersonList == null || jsdPersonList.isEmpty()) {
            log.warn("人员列表为空，跳过头像更新");
            return;
        }

        // 过滤掉number为空的对象
        List<NsfzPerson> validPersons = jsdPersonList.stream()
                .filter(person -> person.getNumber() != null && !person.getNumber().trim().isEmpty())
                .toList();

        if (validPersons.isEmpty()) {
            log.warn("没有有效的人员信息（number字段不为空）");
            return;
        }

        // 按200个一批进行分批处理
        int batchSize = 200;
        for (int i = 0; i < validPersons.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, validPersons.size());
            List<NsfzPerson> batch = validPersons.subList(i, endIndex);

            // 提取number字段
            List<String> numberList = batch.stream()
                    .map(NsfzPerson::getNumber)
                    .collect(Collectors.toList());

            // 调用API查询头像信息
            List<PhotoResponse> photoResponses = queryPhotosByNumbers(numberList);
            log.info("查询头像信息成功: {}", photoResponses);


            // 创建映射以便快速查找，增加更严格的空值检查
            Map<String, String> photoMap = photoResponses.stream()
                    .filter(Objects::nonNull)
                    .filter(photo -> photo.getNumber() != null && !photo.getNumber().trim().isEmpty())
                    .filter(photo -> photo.getAvatar() != null)
                    .collect(Collectors.toMap(
                            PhotoResponse::getNumber,
                            PhotoResponse::getAvatar,
                            (existing, replacement) -> existing
                    ));



            // 更新JsdPerson对象的头像字段
            for (NsfzPerson person : batch) {
                String avatarUrl = photoMap.get(person.getNumber());
                if (avatarUrl != null) {
                    try {
                        String fullImageUrl = "http://172.21.0.213/fapi/" + avatarUrl;
                        String localImagePath = downloadImageToLocal(fullImageUrl,
                                storagePath + person.getNumber() + ".jpg");
                        if (localImagePath != null) {
                            person.setAvatar(localImagePath.replace(storagePath,"imgs/"));
                            log.info("为人员 {} 设置本地头像: {}", person.getNumber(), localImagePath);
                        } else {
                            log.info("为人员 {} 下载头像失败，使用远程URL: {}", person.getNumber(), fullImageUrl);
                        }

                        update.add(person);
                    }catch (Exception e) {
                        e.printStackTrace();
                    }
                    log.info("为人员 {} 设置头像: {}", person.getNumber(), avatarUrl);
                } else {
                    log.info("未找到人员 {} 的头像信息", person.getNumber());
                }
            }
        }
        for (NsfzPerson nsfzPerson : update) {
            nsfzPersonService.update(new UpdateWrapper<NsfzPerson>()
                            .lambda()
                    .set(NsfzPerson::getAvatar,nsfzPerson.getAvatar())
                    .eq(NsfzPerson::getId,nsfzPerson.getId())
            );
        }

        log.info("完成 {} 个人员的头像更新", validPersons.size());
    }

    private String downloadImageToLocal(String imageUrl, String localPath) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                Path path = Paths.get(localPath);
                Files.createDirectories(path.getParent());

                try (InputStream inputStream = connection.getInputStream();
                     FileOutputStream outputStream = new FileOutputStream(localPath)) {

                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }

                    log.info("图片下载成功: {}", localPath);
                    return localPath;
                }
            } else {
                log.error("下载图片失败，HTTP状态码: {}", responseCode);
                return null;
            }
        } catch (IOException e) {
            log.error("下载图片异常: {}", e.getMessage());
            return null;
        }
    }

    private List<PhotoResponse> queryPhotosByNumbers(List<String> numbers) throws IOException {
        Type type = new TypeToken<CommonResp<List<PhotoResponse>>>() {}.getType();
        CommonResp<List<PhotoResponse>> pageResp = OkHttpUtil.sendPostJson(v33, numbers, null, null, type);

        if (pageResp == null) {
            log.error("头像查询API响应为空，请求参数: {}", numbers);
            throw new IOException("API响应为空");
        }

        List<PhotoResponse> data = pageResp.getData();
        if (data == null) {
            log.warn("头像查询API响应数据为空，响应对象: {}", pageResp);
            return new ArrayList<>();
        }

        log.info("头像查询成功，返回 {} 条数据，请求参数数量: {}", data.size(), numbers.size());
        return data;
    }

    public void synPhotoToPersonList() throws IOException {
        List<NsfzPerson> jsdPersonList = nsfzPersonService.list();
        updateAvatarToPersonList(jsdPersonList);
    }

}
