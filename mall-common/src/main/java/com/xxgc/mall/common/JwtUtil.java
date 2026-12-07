package com.xxgc.mall.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类。
 *
 * @author 秦建业
 */
public class JwtUtil {

    private static final String DEFAULT_SECRET = "xxgc-hometown-mall-secret-key-2026";

    /** HS256 密钥的最小长度 */
    private static final int MIN_SECRET_LENGTH = 32;

    private static volatile String secret = DEFAULT_SECRET;

    private static volatile long expireMillis = 8 * 60 * 60 * 1000L;

    private JwtUtil() {
    }

    public static void configure(String configuredSecret, long expireHours) {
        if (configuredSecret == null || configuredSecret.trim().length() < MIN_SECRET_LENGTH) {
            throw new IllegalArgumentException("JWT 密钥长度至少需要 32 个字符");
        }
        if (expireHours <= 0) {
            throw new IllegalArgumentException("JWT 有效期必须大于 0 小时");
        }
        secret = configuredSecret.trim();
        expireMillis = expireHours * 60 * 60 * 1000L;
    }

    public static String createToken(Long userId, String username, String role, String realName) {
        Map<String, Object> claims = new HashMap<>(8);
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        claims.put("realName", realName);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expireMillis))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    public static Claims parse(String token) {
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    public static Claims parseIfValid(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            Claims claims = parse(token);
            Date expiration = claims.getExpiration();
            return expiration != null && expiration.after(new Date()) ? claims : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isValid(String token) {
        return parseIfValid(token) != null;
    }
}
