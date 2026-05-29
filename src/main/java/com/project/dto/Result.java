package com.project.dto;

import com.project.enums.BizCodeEnum;
import com.project.util.ServletUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * 统一响应结果（遵循《前后端接口开发统一规范》）
 * <p>
 * 所有接口必须返回此结构，禁止直接返回业务对象、数组或字符串作为顶层返回。
 *
 * <pre>
 * {
 *   "code": 0,
 *   "message": "success",
 *   "data": {},
 *   "timestamp": 1700000000000,
 *   "traceId": "uuid"
 * }
 * </pre>
 *
 * @param <T> 业务数据类型
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
public class Result<T> {

    /** 业务状态码。0=成功，非0=失败（详见BizCodeEnum） */
    private int code;

    /** 提示消息（可直接展示给用户） */
    private String message;

    /** 业务数据载体 */
    private T data;

    /** 服务端返回时间戳（毫秒） */
    private long timestamp;

    /** 全链路追踪ID */
    private String traceId;

    /** 登录成功时返回的JWT Token（仅在登录接口有值） */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;

    public Result() {
        this.timestamp = Instant.now().toEpochMilli();
    }

    public Result(int code, String message, T data, String traceId, String token) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now().toEpochMilli();
        this.traceId = resolveTraceId(traceId);
        this.token = token;
    }

    // ==================== 私有方法 ====================

    /**
     * 解析traceId：优先使用传入的traceId，其次从MDC中获取（由TraceIdInterceptor生成），
     * 再次从请求头获取，最后兜底生成新UUID。
     * <p>
     * 这样无论请求来自哪里（HTTP请求/拦截器/定时任务），都能保证traceId正确。
     */
    private static String resolveTraceId(String traceId) {
        if (traceId != null && !traceId.isEmpty()) {
            return traceId;
        }
        // 从MDC获取（TraceIdInterceptor在preHandle时放入）
        String mdcTraceId = ServletUtils.getTraceId();
        if (mdcTraceId != null && !mdcTraceId.isEmpty()) {
            return mdcTraceId;
        }
        // 从请求头获取
        var request = ServletUtils.getRequest();
        if (request != null) {
            String headerTraceId = request.getHeader("X-Trace-Id");
            if (headerTraceId != null && !headerTraceId.isEmpty()) {
                return headerTraceId;
            }
        }
        // 兜底生成
        return UUID.randomUUID().toString();
    }

    // ==================== 成功快捷方法 ====================

    /** 操作成功，无返回数据 */
    public static <T> Result<T> success() {
        return new Result<>(0, "操作成功", null, null, null);
    }

    /** 操作成功，带返回数据 */
    public static <T> Result<T> success(T data) {
        return new Result<>(0, "操作成功", data, null, null);
    }

    /** 操作成功，带自定义消息（无返回数据） */
    public static <T> Result<T> success(String message) {
        return new Result<>(0, message, null, null, null);
    }

    /** 操作成功，带自定义消息和返回数据 */
    public static <T> Result<T> successWithData(String message, T data) {
        return new Result<>(0, message, data, null, null);
    }

    /** 操作成功，带返回数据和traceId */
    public static <T> Result<T> success(T data, String traceId) {
        return new Result<>(0, "操作成功", data, null, null);
    }

    /** 操作成功，带返回数据和traceId和token */
    public static <T> Result<T> successWithToken(T data, String traceId, String token) {
        return new Result<>(0, "操作成功", data, traceId, token);
    }

    // ==================== 失败快捷方法 ====================

    /** 使用错误码枚举快速构建失败响应 */
    public static <T> Result<T> fail(BizCodeEnum codeEnum) {
        return new Result<>(codeEnum.getCode(), codeEnum.getMessage(), null, null, null);
    }

    /** 使用错误码枚举 + 自定义消息构建失败响应 */
    public static <T> Result<T> fail(BizCodeEnum codeEnum, String message) {
        return new Result<>(codeEnum.getCode(), message, null, null, null);
    }

    /** 使用错误码枚举 + traceId构建失败响应 */
    public static <T> Result<T> fail(BizCodeEnum codeEnum, String message, String traceId) {
        return new Result<>(codeEnum.getCode(), message, null, traceId, null);
    }

    /** 直接使用code和message构建失败响应 */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null, null, null);
    }

    /** 系统异常兜底 */
    public static <T> Result<T> error() {
        return new Result<>(5000, "系统内部异常", null, null, null);
    }
}
