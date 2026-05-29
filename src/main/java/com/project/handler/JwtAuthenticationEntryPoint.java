package com.project.handler;

import com.project.dto.Result;
import com.project.enums.BizCodeEnum;
import com.project.util.SecurityResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT认证入口点
 * <p>
 * 当用户访问需要认证的接口但未携带有效Token时，由Spring Security回调此处理器。
 * 返回标准JSON格式的401未认证响应，遵循统一返回规范。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        // 获取traceId
        String traceId = (String) request.getAttribute("traceId");

        // 构建未认证响应
        Result<?> result = Result.fail(
                BizCodeEnum.UNAUTHORIZED,
                "未登录或Token缺失，请重新登录",
                traceId
        );

        // 输出JSON格式响应
        SecurityResponseUtil.writeJson(response,
                BizCodeEnum.UNAUTHORIZED.getHttpStatus(),
                result);
    }
}
