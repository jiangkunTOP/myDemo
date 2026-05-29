package com.project.config;

import com.project.dto.Result;
import com.project.enums.BizCodeEnum;
import com.project.util.JwtUtil;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 认证过滤器
 * <p>
 * 继承 {@link OncePerRequestFilter} 确保每个请求只执行一次过滤。
 * 从请求头中提取JWT Token，解析并设置到Spring Security上下文。
 * <p>
 * 流程：
 * <ol>
 *   <li>从 Authorization Header 提取 Bearer Token</li>
 *   <li>JWT 签名/过期校验</li>
 *   <li>将用户信息设置到 SecurityContextHolder</li>
 *   <li>放行请求</li>
 * </ol>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 获取Authorization请求头
        String authHeader = request.getHeader("Authorization");

        // 没有Token直接放行（让Spring Security后续处理或SecurityConfig中的permitAll规则处理）
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // 如果已经认证过，不重复处理
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            // 解析JWT Token
            Claims claims = jwtUtil.getClaims(token);
            String userId = claims.getSubject();
            String role = claims.get("role", String.class);

            // 构建权限列表
            List<GrantedAuthority> authorities = (role != null && !role.isEmpty())
                    ? List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    : List.of();

            // 设置Spring Security认证上下文
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (ExpiredJwtException e) {
            // Token过期
            log.warn("JWT已过期: {}", e.getMessage());
            sendUnauthorized(response, BizCodeEnum.TOKEN_EXPIRED.getCode(), "Token已过期，请重新登录");
            return;

        } catch (SignatureException e) {
            // 签名错误
            log.error("JWT签名验证失败: {}", e.getMessage());
            sendUnauthorized(response, BizCodeEnum.TOKEN_INVALID.getCode(), "Token签名错误");
            return;

        } catch (MalformedJwtException e) {
            // Token格式错误
            log.error("JWT格式错误: {}", e.getMessage());
            sendUnauthorized(response, BizCodeEnum.TOKEN_INVALID.getCode(), "Token格式错误");
            return;

        } catch (JwtException e) {
            // 其他JWT异常
            log.error("JWT验证失败: {}", e.getMessage());
            sendUnauthorized(response, BizCodeEnum.TOKEN_INVALID.getCode(), "Token无效");
            return;

        } catch (Exception e) {
            // 系统异常
            log.error("认证过程发生异常", e);
            sendUnauthorized(response, BizCodeEnum.UNAUTHORIZED.getCode(), "认证失败");
            return;
        }

        // 放行请求
        filterChain.doFilter(request, response);
    }

    /**
     * 输出JSON格式的未认证响应
     */
    private void sendUnauthorized(HttpServletResponse response, int code, String message) throws IOException {
        SecurityContextHolder.clearContext();

        Result<?> result = Result.error(code, message);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(result)
        );
    }
}
