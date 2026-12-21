package com.agentkb.aimodelgateway;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.agentkb.aimodelgateway.mapper")
public class AiModelGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiModelGatewayApplication.class, args);
    }
}
