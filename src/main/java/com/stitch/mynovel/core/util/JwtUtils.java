package com.stitch.mynovel.core.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalUnit;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@ConditionalOnProperty("novel.jwt.secret")
public class JwtUtils {

    @Value("${novel.jwt.secret}")
    private String secret;
    @Value("${novel.jwt.expire-seconds}")
    private Long expireSeconds;

    /**
     * 定义系统标识头常量
     */
    //private static final String HEADER_SYSTEM_KEY = "systemKeyHeader";

    /**
     * 根据用户ID生成JWT
     *
     * @param userId      用户ID
     * @return JWT
     */
    public String generateToken(Long userId) {
        return Jwts.builder()
                .setSubject(userId.toString())
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expireSeconds)))
                .compact();
    }


    /**
     * 解析JWT返回用户ID
     *
     * @param token     JWT
     * @return 用户ID
     */
    public Long parseToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(token);
/*            if (claims.getHeader().get(HEADER_SYSTEM_KEY).equals(systemKey)) {
                return Long.parseLong(claims.getBody().getSubject());
            }*/
            return Long.parseLong(claims.getBody().getSubject());
        } catch (JwtException e) {
            log.warn("JWT解析失败:{}", token);
            // don't trust the JWT!
        }
        return null;
    }


}
