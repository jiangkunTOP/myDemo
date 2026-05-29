package com.project.config;

import com.project.handler.TraceIdInterceptor;
import com.project.service.TraceLogService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * <p>
 * 注册自定义拦截器（TraceId链路追踪）、配置CORS跨域等。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TraceLogService traceLogService;

    public WebConfig(TraceLogService traceLogService) {
        this.traceLogService = traceLogService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册TraceId拦截器，对所有请求生效
        registry.addInterceptor(new TraceIdInterceptor(traceLogService))
                .addPathPatterns("/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-Trace-Id")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
