package com.project.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * JWT 工具类
 * <p>
 * 负责生成和解析JWT Token。
 * 登录成功后使用此工具生成Token，后续请求在Authorization头中携带。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Component
public class JwtUtil {

    /** JWT签名密钥（生产环境应放到配置文件中，注入方式获取） */
    private static final String SECRET = "dahuademo-jwt-secret-key-2026-for-demo-purpose";

    /** Token过期时间：24小时 */
    public static final long EXPIRE = 24 * 60 * 60 * 1000L;

    /** 签名密钥对象 */
    private Key key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT Token
     *
     * @param userId   用户ID
     * @param userName 用户名
     * @param name     姓名
     * @param role     角色
     * @return JWT Token字符串
     */
    public String generateToken(String userId, String userName, String name, String role) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("userName", userName)
                .claim("name", name)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析Token获取Claims
     *
     * @param token JWT Token
     * @return Claims对象
     */
    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 获取用户ID
     *
     * @param token JWT Token
     * @return 用户ID（字符串）
     */
    public String getUserId(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * 获取用户名
     *
     * @param token JWT Token
     * @return 用户名
     */
    public String getUserName(String token) {
        return getClaims(token).get("userName", String.class);
    }

    /**
     * 获取姓名
     *
     * @param token JWT Token
     * @return 姓名
     */
    public String getName(String token) {
        return getClaims(token).get("name", String.class);
    }

    /**
     * 获取角色
     *
     * @param token JWT Token
     * @return 角色
     */
    public String getRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    /**
     * 验证Token是否过期
     *
     * @param token JWT Token
     * @return true=有效，false=已过期或无效
     */
    public boolean validateToken(String token) {
        try {
            Date expiration = getClaims(token).getExpiration();
            return expiration.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
