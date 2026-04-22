package com.youlai.boot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Slf4j
@Configuration
public class WebAppConfigurer implements WebMvcConfigurer {

    @Value("${oss.local.storage-path}")
    private String storagePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry resourceHandlerRegistry) {
        resourceHandlerRegistry.addResourceHandler("/imgs/**","/home/project/images/face/**","/home/project/face/image/**")
                .addResourceLocations("file:"+storagePath);
    }
}