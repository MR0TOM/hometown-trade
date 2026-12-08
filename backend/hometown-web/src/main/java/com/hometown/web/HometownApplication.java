package com.hometown.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 洛阳特色产品交易平台启动类。
 * 接口文档：http://localhost:8080/swagger-ui/index.html
 */
@SpringBootApplication(scanBasePackages = "com.hometown")
@MapperScan("com.hometown.dao.mapper")
public class HometownApplication {

    public static void main(String[] args) {
        SpringApplication.run(HometownApplication.class, args);
    }
}
