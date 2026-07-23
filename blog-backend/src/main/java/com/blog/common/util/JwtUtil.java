package com.blog.common.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类 — 生成和校验登录令牌（Token）
 *
 * ========== JWT 是什么？ ==========
 * JWT（JSON Web Token）是一个加密的字符串，用户的登录信息存在里面。
 * 登录成功后后端生成 Token 返回给前端，之后每次请求前端在 Header 里带上它：
 *   Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.xxx
 * 后端解密 Token 就知道是谁在操作，不需要每次查数据库。
 *
 * ========== Token 的结构（三部分，用 . 分隔）==========
 * Header.Payload.Signature
 *   Header  → 算法类型（HS256）
 *   Payload → 存储的数据（用户ID、用户名、过期时间）
 *   Signature → 签名，防止篡改（用密钥加密前两部分生成的）
 *
 * ========== 密钥说明 ==========
 * 生产环境必须用长而随机的密钥（存在 application.yml 的 blog.jwt.secret 里），
 * 如果配置的密钥太短（< 32 字节），构造方法会自动用 HS256 生成一个安全的，
 * 但这意味着每次重启 Token 都会失效，已登录用户需要重新登录。
 */
@Component  // 声明这是 Spring 管理的 Bean，其他类可以通过 @RequiredArgsConstructor 注入
public class JwtUtil {

    /** 签名密钥（加密和验证都用同一把） */
    private final SecretKey secretKey;

    /** Token 有效期，默认 604800 秒 = 7 天（从 application.yml 读取） */
    @Value("${blog.jwt.expiration:604800}")
    private long expiration;

    /**
     * 构造方法 — Spring 启动时调用，从配置文件中读取密钥并初始化
     * @Value 注解从 application.yml 里读取 blog.jwt.secret 的值
     */
    public JwtUtil(@Value("${blog.jwt.secret}") String secret) {
        // 确保密钥长度 >= 256位（HS256 算法要求）
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // 配置的密钥太短，自动生成一个安全的（但每次重启会变）
            this.secretKey = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
        } else {
            this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
    }

    /**
     * 生成 JWT Token（登录成功后调用）
     * @param userId   用户ID，存在 Token 的 subject 字段
     * @param username 用户名，存在 Token 的自定义字段
     * @return Token 字符串，格式：xxx.yyy.zzz
     */
    public String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expiration * 1000);  // 秒→毫秒

        return Jwts.builder()
                .subject(String.valueOf(userId))  // 主题 = 用户ID
                .claim("username", username)       // 自定义字段：用户名
                .issuedAt(now)                     // 签发时间
                .expiration(expireDate)            // 过期时间
                .signWith(secretKey)               // 用密钥签名
                .compact();                         // 压缩成字符串
    }

    /**
     * 从 Token 中解析出用户 ID（已通过校验后才调用）
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.getSubject());  // subject 里存的就是用户ID
    }

    /**
     * 校验 Token 是否有效（没被篡改、没过期）
     * @return true=有效, false=无效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);  // 能正常解析说明 Token 没问题
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;  // 解析失败 = Token 被篡改或已过期
        }
    }

    /**
     * 解析 Token 的私有方法（生成和校验都复用这段逻辑）
     * 流程：验证签名 → 解析 claims（负载数据）
     */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)  // 用同一把密钥验证签名
                .build()
                .parseSignedClaims(token)
                .getPayload();          // 获取 Payload 部分（用户数据）
    }
}
