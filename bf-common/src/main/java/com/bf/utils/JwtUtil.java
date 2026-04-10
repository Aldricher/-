package com.bf.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtil {
    /**
     * 生成 jwt
     * 使用 Hs256 算法，私匙使用固定秘钥
     *
     * @param secretKey jwt 秘钥
     * @param ttlMillis jwt 过期时间 (毫秒)
     * @param claims    设置的信息
     * @return
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        // 生成 JWT 的时间
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);

        // 创建签名密钥 - 确保密钥长度 >= 256 位 (32 字节)
        SecretKey key;
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        
        if (keyBytes.length >= 32) {
            // 密钥长度足够，直接使用
            key = Keys.hmacShaKeyFor(keyBytes);
        } else {
            // 密钥太短，使用固定前缀扩展至安全长度
            String secureKey = "sky-jwt-secret-key-" + secretKey;
            while (secureKey.getBytes(StandardCharsets.UTF_8).length < 32) {
                secureKey += "-secure";
            }
            key = Keys.hmacShaKeyFor(secureKey.getBytes(StandardCharsets.UTF_8));
        }

        // 设置 jwt 的 body
        JwtBuilder builder = Jwts.builder()
                .setClaims(claims)
                .signWith(key)
                .setExpiration(exp);

        return builder.compact();
    }

    /**
     * Token解密
     *
     * @param secretKey jwt秘钥 此秘钥一定要保留好在服务端, 不能暴露出去, 否则sign就可以被伪造, 如果对接多个客户端建议改造成多个
     * @param token     加密后的token
     * @return
     */
    public static Claims parseJWT(String secretKey, String token) {
        // 创建签名密钥 - 确保密钥长度 >= 256 位 (32 字节),与 createJWT 保持一致
        SecretKey key;
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        
        if (keyBytes.length >= 32) {
            // 密钥长度足够，直接使用
            key = Keys.hmacShaKeyFor(keyBytes);
        } else {
            // 密钥太短，使用固定前缀扩展至安全长度
            String secureKey = "sky-jwt-secret-key-" + secretKey;
            while (secureKey.getBytes(StandardCharsets.UTF_8).length < 32) {
                secureKey += "-secure";
            }
            key = Keys.hmacShaKeyFor(secureKey.getBytes(StandardCharsets.UTF_8));
        }
        
        // 得到 DefaultJwtParser
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getBody();
        return claims;
    }

}
