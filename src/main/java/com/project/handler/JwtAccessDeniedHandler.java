package com.project.handler;

import com.project.dto.Result;
import com.project.enums.BizCodeEnum;
import com.project.util.SecurityResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT权限拒绝处理器
 * <p>
 * 当已登录用户访问没有权限的接口时，由Spring Security回调此处理器。
 * 返回标准JSON格式的403无权限响应，遵循统一返回规范。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        // 获取traceId
        String traceId = (String) request.getAttribute("traceId");

        // 构建无权限响应
        Result<?> result = Result.fail(
                BizCodeEnum.FORBIDDEN,
                traceId
        );

        // 输出JSON格式响应
        SecurityResponseUtil.writeJson(response,
                BizCodeEnum.FORBIDDEN.getHttpStatus(),
                result);
    }
}
