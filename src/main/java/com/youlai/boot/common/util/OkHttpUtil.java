package com.youlai.boot.common.util;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;

@Slf4j
public class OkHttpUtil {

    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new GsonBuilder().disableHtmlEscaping().create();


    // 发送GET请求并返回指定类型对象
    public static <T> T sendGet(String url, Map<String, String> headers, Class<T> clazz,Type type) throws IOException {
        Request.Builder requestBuilder = new Request.Builder().url(url);

        // 添加请求头
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }

        Request request = requestBuilder.build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

            String responseBody = response.body().string();
            if(type!=null){
                return gson.fromJson(responseBody, type);
            }
            return gson.fromJson(responseBody, clazz);
        }
    }


    // 发送POST请求并返回指定类型对象（带JSON请求体）
    public static <T> T sendPostJson(String url, Object requestBodyObject, Map<String, String> headers, Class<T> clazz,Type type) throws IOException {
        String jsonInputString = JSONObject.toJSONString(requestBodyObject);
        log.info("发送POST请求: URL={}, 请求体={}", url, jsonInputString);
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(jsonInputString, JSON);
        Request.Builder requestBuilder = new Request.Builder().url(url).post(body);
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }
        Request request = requestBuilder.build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()){
                log.error("POST请求失败: URL={}, 状态码={}", url, response.code());
                throw new IOException("Unexpected code " + response);
            }
            String responseBody = response.body().string();
            log.info("POST请求成功: URL={}, 响应={}", url, responseBody);
            try {
                if (type != null) {
                    return gson.fromJson(responseBody, type);
                }
                return gson.fromJson(responseBody, clazz);
            } catch (Exception e) {
                log.error("JSON反序列化失败: URL={}, 响应内容={}, 错误: {}", url, responseBody, e.getMessage());
                throw e;
            }
        }
    }
}