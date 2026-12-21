package com.agentkb.aimodelgateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 默认连接超时、读取超时（单位毫秒）
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(50000);
        return new RestTemplate(factory);
    }
}
