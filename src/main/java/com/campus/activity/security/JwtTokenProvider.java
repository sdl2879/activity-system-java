package com.campus.activity.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Token 提供者/工具类
 * 负责 Token 的生成、解析用户信息、验证有效性
 */
@Component
public class JwtTokenProvider {

    // 从配置文件 (application.yml) 读取密钥，用于签名和验证
    // 注意：生产环境中该密钥应足够复杂且保密
    @Value("${jwt.secret}")
    private String secret;

    // 从配置文件读取 Token 过期时间 (毫秒)
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成 JWT Token
     * @param username 载荷中的主题（通常为用户名）
     * @return 签名字符串
     */
    public String generateToken(String username) {
        Date now = new Date(); // 当前时间
        Date expiryDate = new Date(now.getTime() + expiration); // 过期时间

        // 构建 JWT
        return Jwts.builder()
                .subject(username)          // 设置主题 (Subject)
                .issuedAt(now)              // 设置签发时间 (Issued At)
                .expiration(expiryDate)     // 设置过期时间 (Expiration) - JWT 0.12+ 新写法
                .signWith(getSigningKey())  // 使用 HMAC-SHA 密钥进行签名
                .compact();                 // 压缩并序列化为字符串
    }

    /**
     * 从 Token 中解析用户名
     * @param token JWT 字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        // 解析 Token 并获取 Payload (Claims)
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey()) // 设置验证密钥，若签名不匹配会抛出异常
                .build()
                .parseSignedClaims(token)    // 解析并验证签名
                .getPayload();               // 获取载荷内容

        return claims.getSubject(); // 返回主题字段
    }

    /**
     * 验证 Token 是否有效
     * @param token JWT 字符串
     * @return true: 有效 (未过期且签名正确); false: 无效
     */
    public boolean validateToken(String token) {
        try {
            // 尝试解析并验证 Token
            // 如果 Token 过期、签名错误或格式不对，下方 catch 块会捕获异常
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 捕获 JWT 相关异常 (如 ExpiredJwtException, MalformedJwtException 等)
            // 这里可以选择记录日志，然后返回 false
            return false;
        }
    }

    /**
     * 实现基于角色的权限控制 (RBAC)
     * 获取签名密钥
     * 将配置的字符串密钥转换为符合 HS256 算法要求的 SecretKey 对象
     * @return SecretKey 对象
     */
    private SecretKey getSigningKey() {
        // 将字符串转换为 UTF-8 字节数组
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        // 使用 Keys 工具类生成安全的 HMAC-SHA 密钥
        // 推荐使用 hmacShaKeyFor 而不是 deprecated 的 parseClaimsJws().setSigningKey()
        return Keys.hmacShaKeyFor(keyBytes);
    }
}