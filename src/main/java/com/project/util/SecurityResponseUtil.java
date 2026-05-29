package com.project.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.dto.Result;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Security响应工具类
 * <p>
 * 用于在Spring Security过滤器链中直接输出JSON格式的统一响应。
 * 当鉴权失败、Token无效等情况时，通过此工具类返回标准Result结构。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public class SecurityResponseUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 将Result对象以JSON格式写入HttpServletResponse
     *
     * @param response   HTTP响应对象
     * @param httpStatus HTTP状态码
     * @param result     统一响应结果
     * @throws IOException IO异常
     */
    public static void writeJson(HttpServletResponse response,
                                  int httpStatus,
                                  Result<?> result) throws IOException {
        response.setStatus(httpStatus);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(MAPPER.writeValueAsString(result));
    }
}
