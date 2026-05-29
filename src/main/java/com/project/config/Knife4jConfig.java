package com.project.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / Swagger 接口文档配置
 * <p>
 * 配置接口文档基本信息、全局请求头参数（Authorization）。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                // 添加全局请求头参数 Authorization
                .components(new Components()
                        .addParameters("Authorization", new Parameter()
                                .in("header")
                                .name("Authorization")
                                .description("认证Token，格式：Bearer xxxxx")
                                .required(true)
                                .schema(new StringSchema())))
                // 配置接口文档基本信息
                .info(getApiInfo());
    }

    private Info getApiInfo() {
        return new Info()
                .title("信息发布接口文档")
                .description("信息发布 - 提供设备初始化、登录、抓拍、重启等接口管理功能")
                .contact(new Contact().name("姜坤").url("").email(""))
                .version("v1.0.0");
    }
}
