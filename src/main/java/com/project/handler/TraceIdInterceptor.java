package com.project.handler;

import com.project.entity.TraceLog;
import com.project.service.TraceLogService;
import com.project.util.IpUtils;
import com.project.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * TraceId 链路追踪拦截器
 * <p>
 * 功能：
 * <ul>
 *   <li>仅为 POST 请求生成或透传 traceId</li>
 *   <li>GET/PUT/DELETE 等查询类请求不生成链路追踪</li>
 *   <li>记录请求信息到 MDC 和 trace_log 表</li>
 *   <li>在请求完成后异步保存链路追踪记录</li>
 * </ul>
 * <p>
 * 【注意】只有 POST 请求需要链路追踪和幂等校验，GET 请求不做追踪。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public class TraceIdInterceptor implements HandlerInterceptor {

    /** 请求头中traceId的字段名 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /** MDC中traceId的key */
    private static final String TRACE_ID_KEY = "traceId";

    /** Request中存储起始时间的key */
    private static final String START_TIME_KEY = "_trace_start_time";

    /** Request中存储TraceLog的key */
    private static final String TRACE_LOG_KEY = "_trace_log";

    private final TraceLogService traceLogService;

    public TraceIdInterceptor(TraceLogService traceLogService) {
        this.traceLogService = traceLogService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {

        String path = request.getRequestURI();

        // 忽略Swagger/Knife4j等接口文档请求
        if (path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger")
                || path.startsWith("/doc.html")
                || path.startsWith("/webjars")
                || path.startsWith("/knife4j")) {
            return true;
        }

        // 仅 POST 请求需要链路追踪和幂等校验
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 记录请求开始时间
        request.setAttribute(START_TIME_KEY, System.currentTimeMillis());

        // 从请求头获取traceId，无则后端兜底生成
        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }

        // 设置到request属性和MDC
        request.setAttribute(TRACE_ID_KEY, traceId);
        MDC.put(TRACE_ID_KEY, traceId);

        // 响应头回传traceId
        response.setHeader(TRACE_ID_HEADER, traceId);

        // 获取用户ID
        String userId;
        try {
            userId = SecurityUtils.getUserId();
        } catch (Exception e) {
            userId = "anonymous";
        }

        // 构建TraceLog对象
        TraceLog traceLog = new TraceLog();
        traceLog.setTraceId(traceId);
        traceLog.setRequestUri(path);
        traceLog.setHttpMethod(request.getMethod());
        traceLog.setIp(IpUtils.getIpAddr(request));
        traceLog.setUserId(userId);
        traceLog.setUserAgent(request.getHeader("User-Agent"));
        traceLog.setRequestTime(LocalDateTime.now());

        // 读取请求体（对ContentCachingRequestWrapper生效）
        if (request instanceof ContentCachingRequestWrapper wrapper) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                String body = new String(buf, StandardCharsets.UTF_8);
                traceLog.setRequestParams(body.length() > 2000 ? body.substring(0, 2000) : body);
            }
        }

        request.setAttribute(TRACE_LOG_KEY, traceLog);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {

        // 仅处理POST请求（与preHandle对应）
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return;
        }

        String traceId = (String) request.getAttribute(TRACE_ID_KEY);
        if (traceId == null) {
            MDC.remove(TRACE_ID_KEY);
            return;
        }

        TraceLog traceLog = (TraceLog) request.getAttribute(TRACE_LOG_KEY);
        if (traceLog == null) {
            MDC.remove(TRACE_ID_KEY);
            return;
        }

        // 计算耗时
        Long startTime = (Long) request.getAttribute(START_TIME_KEY);
        if (startTime != null) {
            traceLog.setCostTimeMs(System.currentTimeMillis() - startTime);
        }

        // 记录响应信息
        traceLog.setResponseTime(LocalDateTime.now());
        traceLog.setHttpStatus(response.getStatus());

        // 异步保存链路追踪记录
        traceLogService.saveAsync(traceLog);

        // 清理MDC
        MDC.remove(TRACE_ID_KEY);
    }
}
