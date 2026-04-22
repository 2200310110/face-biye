package com.youlai.boot.moudle.forward.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.youlai.boot.moudle.forward.mapper.ForwardMapper;
import com.youlai.boot.moudle.forward.model.entity.Url;
import com.youlai.boot.moudle.forward.service.impl.ForwardService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class ForwardServiceImpl implements ForwardService {

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private ForwardMapper forwardMapper;

    @Override
    public Object forward(Map<String, Object> requestData, HttpServletRequest request) {

        String method = request.getMethod();
        Object typeObj = requestData.get("type");
        Object systemObj = requestData.get("system");

        if (typeObj == null || systemObj == null) {
            throw new IllegalArgumentException("type and system parameters are required");
        }
        Integer type = (Integer) typeObj;
        Integer system = (Integer) systemObj;
        List<Url> urls = forwardMapper.selectList(new QueryWrapper<Url>()
                .lambda()
                .eq(Url::getType, type)
                .eq(Url::getSystem, system)
                .last("LIMIT 1")
        );
        if (urls == null || urls.isEmpty()) {
            throw new RuntimeException("No forward URL found for type: " + type + ", system: " + system);
        }
        Url targetUrl = urls.get(0);
        if (targetUrl == null || targetUrl.getUrl() == null) {
            throw new RuntimeException("Invalid forward URL configuration");
        }
        HttpMethod httpMethod;
        try {
            httpMethod = HttpMethod.valueOf(method);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);
        try {
            ResponseEntity<Object> response = restTemplate.exchange(
                    targetUrl.getUrl(),
                    httpMethod,
                    requestEntity,
                    Object.class
            );
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Forward request failed: " + e.getMessage(), e);
        }
    }

}
