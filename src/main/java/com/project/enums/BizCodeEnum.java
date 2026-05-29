package com.project.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务错误码枚举
 * <p>
 * 遵循《前后端接口开发统一规范》：
 * <ul>
 *   <li>0：成功</li>
 *   <li>1000–1999：通用错误（参数/格式/频控/幂等冲突等）</li>
 *   <li>2000–2999：认证与权限（登录、token、权限）</li>
 *   <li>3000–3999：业务校验错误</li>
 *   <li>4000–4999：资源/依赖错误</li>
 *   <li>5000–5999：系统异常</li>
 * </ul>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Getter
@AllArgsConstructor
public enum BizCodeEnum {

    /** 成功 */
    SUCCESS(0, "success", 200),

    // ==================== 通用错误 1000-1999 ====================
    /** 未知错误（兜底） */
    UNKNOWN_ERROR(1000, "未知错误", 200),
    /** 参数缺失 */
    PARAM_MISSING(1001, "参数缺失", 200),
    /** 参数格式错误 */
    PARAM_FORMAT_ERROR(1002, "参数格式错误", 200),
    /** 参数校验失败（字段级校验） */
    PARAM_VALIDATION_FAIL(1003, "参数校验失败", 200),
    /** 请求过于频繁 */
    TOO_FREQUENT(1004, "请求过于频繁", 200),
    /** 幂等冲突 */
    IDEMPOTENT_CONFLICT(1005, "幂等冲突", 200),
    /** 不支持的媒体类型 */
    UNSUPPORTED_MEDIA_TYPE(1006, "不支持的媒体类型", 415),

    // ==================== 认证与权限 2000-2999 ====================
    /** 未登录 / token 缺失 */
    UNAUTHORIZED(2001, "未登录或Token缺失，请重新登录", 401),
    /** token 无效 */
    TOKEN_INVALID(2002, "Token无效", 401),
    /** token 过期 */
    TOKEN_EXPIRED(2003, "Token已过期，请重新登录", 401),
    /** 无权限 */
    FORBIDDEN(2004, "无权限访问", 403),
    /** 账号被禁用 */
    ACCOUNT_DISABLED(2005, "账号被禁用", 403),

    // ==================== 业务校验 3000-3999 ====================
    /** 业务字段校验失败 */
    BUSINESS_FIELD_FAIL(3001, "业务字段校验失败", 200),
    /** 业务状态不允许 */
    BUSINESS_STATUS_INVALID(3002, "业务状态不允许", 200),

    // ==================== 资源/依赖 4000-4999 ====================
    /** 资源不存在（如用户不存在） */
    RESOURCE_NOT_FOUND(4001, "资源不存在", 404),
    /** 资源已存在（如用户名重复） */
    RESOURCE_ALREADY_EXISTS(4002, "资源已存在", 409),
    /** 资源冲突/重复 */
    RESOURCE_CONFLICT(4003, "资源冲突/重复", 409),
    /** 外部依赖不可用 */
    EXTERNAL_DEPENDENCY_ERROR(4003, "外部依赖不可用", 502),

    // ==================== 系统异常 5000-5999 ====================
    /** 系统内部异常（兜底） */
    SYSTEM_ERROR(5000, "系统内部异常", 500),
    /** 数据库异常 */
    DB_ERROR(5001, "数据库异常", 500),
    /** 序列化/反序列化异常 */
    SERIALIZATION_ERROR(5003, "序列化/反序列化异常", 500);

    /** 业务状态码（前端以此判断业务成功与否） */
    private final int code;
    /** 提示消息（可直接展示给用户） */
    private final String message;
    /** 对应的HTTP状态码 */
    private final int httpStatus;
}
