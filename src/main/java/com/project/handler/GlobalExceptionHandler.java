package com.project.handler;

import com.project.dto.Result;
import com.project.enums.BizCodeEnum;
import com.project.exception.BizException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器
 * <p>
 * 统一拦截所有Controller层抛出的异常，转换为标准的 {@link Result} 格式返回。
 * 确保前端永远收到统一格式的响应，不会暴露堆栈/SQL等内部细节。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常处理
     * <p>
     * 业务代码主动抛出的BizException，携带标准错误码和友好提示。
     */
    @ExceptionHandler(BizException.class)
    public Result<?> handleBizException(BizException e) {
        log.warn("业务异常: code={}, message={}", e.getBizCodeEnum().getCode(), e.getMessage());
        return Result.fail(e.getBizCodeEnum(), e.getMessage());
    }

    /**
     * Spring Security认证异常（未登录/Token无效等）
     * <p>
     * 兜底处理，JWT过滤器本身已处理大部分认证异常，此处防止遗漏。
     */
    @ExceptionHandler(AuthenticationException.class)
    public Result<?> handleAuthenticationException(AuthenticationException e) {
        log.warn("认证异常: {}", e.getMessage());
        return Result.fail(BizCodeEnum.UNAUTHORIZED);
    }

    /**
     * Spring Security权限异常（无权限访问）
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result<?> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限不足: {}", e.getMessage());
        return Result.fail(BizCodeEnum.FORBIDDEN);
    }

    /**
     * 参数校验异常（@Validated校验失败）
     */
    @ExceptionHandler(org.springframework.validation.BindException.class)
    public Result<?> handleBindException(org.springframework.validation.BindException e) {
        String message = e.getBindingResult().getAllErrors().stream()
                .map(err -> err.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        log.warn("参数校验异常: {}", message);
        return Result.fail(BizCodeEnum.PARAM_VALIDATION_FAIL, message);
    }

    /**
     * 静态资源找不到异常处理（如 favicon.ico）
     * <p>
     * 浏览器自动请求 favicon.ico 等静态资源时，不做任何处理，静默忽略。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public void handleNoResourceFoundException(NoResourceFoundException e,
                                                HttpServletResponse response) throws Exception {
        log.debug("静态资源找不到: {}", e.getMessage());
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
    }

    /**
     * 兜底异常处理
     * <p>
     * 所有未明确处理的异常由此方法兜底，防止暴露内部细节。
     * 生产环境禁止将异常堆栈返回给前端。
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error();
    }
}
