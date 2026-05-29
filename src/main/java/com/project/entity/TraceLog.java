package com.project.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 链路追踪记录实体
 * <p>
 * 对应数据库表 trace_log，记录每个请求的完整链路信息。
 * 包括请求来源、参数、响应、耗时等，用于全链路排查和监控。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
public class TraceLog {

    /** 主键ID */
    private Long id;

    /** 链路追踪ID */
    private String traceId;

    /** 请求URI，如 /api/dahua/init */
    private String requestUri;

    /** HTTP方法，如 GET、POST */
    private String httpMethod;

    /** 客户端IP */
    private String ip;

    /** 操作用户ID */
    private String userId;

    /** 请求参数（JSON格式） */
    private String requestParams;

    /** 响应体（JSON格式，截取前5000字符） */
    private String responseBody;

    /** HTTP状态码 */
    private Integer httpStatus;

    /** 请求耗时（毫秒） */
    private Long costTimeMs;

    /** 请求时间 */
    private LocalDateTime requestTime;

    /** 响应时间 */
    private LocalDateTime responseTime;

    /** 用户代理字符串 */
    private String userAgent;
}
