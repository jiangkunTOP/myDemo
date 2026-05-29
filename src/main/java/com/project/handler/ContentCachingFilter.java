package com.project.handler;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

/**
 * 请求/响应缓存过滤器
 * <p>
 * 仅对 POST 请求做缓存包装，使拦截器(TraceIdInterceptor)能读取到请求体和响应体。
 * GET/DELETE/PUT 等请求不做缓存包装。
 * <p>
 * 【注意】multipart文件上传请求不做缓存包装，避免大文件内存溢出。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Order(1)
@Component
public class ContentCachingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 仅 POST 请求需要缓存包装（GET无需链路追踪和幂等校验）
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // 文件上传请求不做缓存包装
        String contentType = request.getContentType();
        boolean isMultipart = contentType != null && contentType.toLowerCase().startsWith("multipart/");

        if (isMultipart) {
            filterChain.doFilter(request, response);
        } else {
            // 包装为可重复读取的版本
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
            filterChain.doFilter(wrappedRequest, wrappedResponse);
            wrappedResponse.copyBodyToResponse();
        }
    }
}
