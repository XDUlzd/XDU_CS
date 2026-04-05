// JwtUtils.java (位于 com.bus_safety_management.utils 包)
package com.bus_safety_management.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtils {

    // 密钥，生产环境中应使用复杂且安全的随机字符串
    // 假设从配置文件 application.properties/yml 读取
    @Value("${jwt.secret:A_VERY_LONG_AND_SECURE_SECRET_KEY_FOR_BUS_SAFETY_MANAGEMENT_SYSTEM}")
    private String secret;

    // Token 有效期：7天
    private final long expiration = TimeUnit.DAYS.toMillis(7);

    /**
     * 从配置文件密钥生成 Key 对象
     */
// JwtUtils.java
// ...
    private Key getSigningKey() {
        byte[] keyBytes = this.secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    /**
     * 核心方法：生成 JWT Token
     * @param userId 用户ID
     * @param role 用户角色
     * @return JWT Token 字符串
     */
    public String generateToken(String userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        // 载荷 (Claims) 中存储用户的关键信息，这里是 userId 和 role
        claims.put("userId", userId);
        claims.put("role", role);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userId) // 主题，通常是用户ID
                .setIssuedAt(new Date(System.currentTimeMillis())) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // 过期时间
                .signWith(getSigningKey()) // 签名算法和密钥
                .compact();
    }

    /**
     * 核心方法：解析 JWT Token 并获取 Claims
     */
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证 Token 是否有效
     * @param token 待验证的 Token
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Token 签名无效、过期、格式错误等
            System.err.println("JWT Validation Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * 从 Token 中获取用户 ID
     */
    public String getUserIdFromToken(String token) {
        return (String) extractClaims(token).get("userId");
    }

    /**
     * 从 Token 中获取用户角色
     */
    public String getRoleFromToken(String token) {
        return (String) extractClaims(token).get("role");
    }
}