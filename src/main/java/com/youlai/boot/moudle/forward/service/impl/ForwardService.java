package com.youlai.boot.moudle.forward.service.impl;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface ForwardService {
    Object forward(Map<String, Object> requestData, HttpServletRequest request);
}
