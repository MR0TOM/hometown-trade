package com.hometown.web.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.github.pagehelper.PageInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.Properties;

/**
 * MyBatis-Plus 配置：
 * 1) 注入 PageHelper 分页拦截器（与 MyBatis-Plus 共用同一个 SqlSessionFactory）；
 * 2) 公共字段自动填充 createTime / updateTime。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public ConfigurationCustomizer pageHelperCustomizer() {
        return configuration -> {
            PageInterceptor interceptor = new PageInterceptor();
            Properties properties = new Properties();
            properties.setProperty("helperDialect", "mysql");
            properties.setProperty("reasonable", "true");
            properties.setProperty("supportMethodsArguments", "true");
            interceptor.setProperties(properties);
            configuration.addInterceptor(interceptor);
        };
    }

    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }
        };
    }
}

