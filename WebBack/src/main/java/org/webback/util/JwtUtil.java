package org.webback.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.webback.entity.User;
import org.webback.service.UserService;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class JwtUtil {

    // 签名密钥
    private Key key;


    // Token 有效时间（1 天）
    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

    @PostConstruct
    public void init() {
        // 初始化密钥（可换成读取配置）
        this.key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    }

    // 生成 Token
    public String generateToken(String username, String userId) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        Date exp = new Date(nowMillis + EXPIRATION_TIME);

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)  // 把userId放进去
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }


    // 提取用户名
    public String extractUsername(String token) {
        return parseToken(token).getBody().getSubject();
    }

    // 判断 token 是否有效
    public boolean isTokenValid(String token) {
        try {
            parseToken(token); // 成功解析即为合法
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 解析 token
    public Jws<Claims> parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

}
