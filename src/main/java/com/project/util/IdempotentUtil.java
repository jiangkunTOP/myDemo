package com.project.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 幂等校验工具类
 * <p>
 * 提供请求体的SHA-256哈希计算功能。
 * 用于幂等校验时，根据请求体内容生成唯一的payloadHash。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Component
public class IdempotentUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.registerModule(new JavaTimeModule());
        MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * 计算对象的SHA-256哈希
     * <p>
     * 将对象序列化为JSON后，计算SHA-256哈希值（十六进制字符串）。
     *
     * @param obj 任意可序列化的对象
     * @return 64位十六进制SHA-256哈希值
     */
    public String hash(Object obj) {
        try {
            String json = MAPPER.writeValueAsString(obj);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(json.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("计算SHA-256哈希失败", e);
        }
    }
}
