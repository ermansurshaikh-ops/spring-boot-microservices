package com.ecommerce.orderservice.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

@Service
public class RedisAccessTokenService {

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;

    public RedisAccessTokenService(
            StringRedisTemplate redisTemplate,
            JwtService jwtService) {
        this.redisTemplate = redisTemplate;
        this.jwtService = jwtService;
    }

    public void revokeAccessToken(String token) {

        Date expiration = jwtService.extractExpiration(token);

        long remainingTime =
                expiration.getTime() - System.currentTimeMillis();

        if (remainingTime > 0) {
            redisTemplate.opsForValue().set(
                    "revoked_access_token:" + token,
                    "REVOKED",
                    Duration.ofMillis(remainingTime)
            );
        }
    }

    public boolean isAccessTokenRevoked(String token) {

        return Boolean.TRUE.equals(
                redisTemplate.hasKey("revoked_access_token:" + token)
        );
    }
}