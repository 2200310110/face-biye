package com.youlai.boot.config;

import com.youlai.boot.core.netty.EchoServer;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NettyConfig {

   @PostConstruct
    public void  echoServerHandler() {
       new EchoServer(9999);
    }
}
