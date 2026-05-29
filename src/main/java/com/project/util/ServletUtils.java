package com.project.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Servlet工具类
 * <p>
 * 提供获取当前请求/响应对象的静态方法，方便在非Controller层获取请求上下文信息。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public class ServletUtils {

    /**
     * 获取当前请求对象
     *
     * @return HttpServletRequest，如果不在请求线程中则返回null
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * 获取当前响应对象
     *
     * @return HttpServletResponse，如果不在请求线程中则返回null
     */
    public static HttpServletResponse getResponse() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getResponse() : null;
    }

    /**
     * 获取当前请求的TraceId（从MDC中获取）
     * <p>
     * traceId是由TraceIdInterceptor在preHandle时放入MDC的，
     * 此处直接从MDC中读取，避免重复解析请求头或request属性。
     *
     * @return traceId，获取不到时返回null
     */
    public static String getTraceId() {
        return MDC.get("traceId");
    }

    /**
     * 获取请求的真实IP
     *
     * @return IP地址
     */
    public static String getRemoteAddr() {
        return IpUtils.getIpAddr(getRequest());
    }
}
