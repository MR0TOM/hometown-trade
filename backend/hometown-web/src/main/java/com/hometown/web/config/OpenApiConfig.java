package com.hometown.web.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger3 / OpenAPI 文档配置，访问 /swagger-ui.html 即可调试全部接口。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hometownOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("洛邑风物 · 洛阳特色产品交易平台 API")
                        .version("1.0.0")
                        .description("Spring Boot 3 + MyBatis-Plus + MySQL 8 实现的课程设计接口文档")
                        .contact(new Contact().name("计科 241 课程设计小组")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
