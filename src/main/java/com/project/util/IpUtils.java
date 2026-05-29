package com.project.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * IP地址工具类
 * <p>
 * 从HTTP请求中获取客户端的真实IP地址。
 * 支持经过代理（Nginx、CDN）后的IP透传。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public class IpUtils {

    /**
     * 获取请求的真实IP地址
     * <p>
     * 依次尝试以下Header获取客户端的原始IP：
     * <ol>
     *   <li>x-forwarded-for（最常见的代理转发Header）</li>
     *   <li>Proxy-Client-IP（Apache代理）</li>
     *   <li>WL-Proxy-Client-IP（WebLogic代理）</li>
     *   <li>request.getRemoteAddr()（直连IP，兜底）</li>
     * </ol>
     *
     * @param request HTTP请求对象
     * @return IP地址字符串，若request为null则返回"unknown"
     */
    public static String getIpAddr(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }

        // 从x-forwarded-for头获取IP（最常见）
        String ip = request.getHeader("x-forwarded-for");

        // 从Proxy-Client-IP头获取IP
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }

        // 从WL-Proxy-Client-IP头获取IP
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }

        // 兜底：使用远程地址
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 处理IPv6本地地址 -> IPv4本地地址
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }

        // 如果包含多个IP（代理链），取第一个
        return ip.split(",")[0].trim();
    }
}
