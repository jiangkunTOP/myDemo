package com.project.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 安全工具类
 * <p>
 * 从Spring Security上下文中获取当前登录用户的信息。
 * 登录认证后，JWT过滤器会将用户ID设置到SecurityContext中。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户的Authentication对象
     *
     * @return Authentication，可能为null
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取当前登录用户的ID（JWT中的subject）
     *
     * @return 用户ID字符串，如未登录返回null
     */
    public static String getUserId() {
        Authentication auth = getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return null;
        }
        // JWT过滤器中设置的是userId字符串
        return auth.getPrincipal().toString();
    }

    /**
     * 获取当前登录用户的角色列表
     *
     * @return 角色名称列表
     */
    public static List<String> getRoles() {
        Authentication auth = getAuthentication();
        if (auth == null) {
            return List.of();
        }
        return auth.getAuthorities().stream()
                .map(granted -> {
                    // 去掉"ROLE_"前缀返回原始角色名
                    String authority = granted.getAuthority();
                    if (authority.startsWith("ROLE_")) {
                        return authority.substring(5);
                    }
                    return authority;
                })
                .collect(Collectors.toList());
    }
}
