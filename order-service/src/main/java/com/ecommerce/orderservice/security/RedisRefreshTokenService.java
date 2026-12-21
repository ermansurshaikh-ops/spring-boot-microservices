
package com.ecommerce.orderservice.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Objects;

@Service
public class RedisRefreshTokenService {

    private final StringRedisTemplate redisTemplate;

    public RedisRefreshTokenService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveRefreshToken(String username, String token) {
        redisTemplate.opsForValue().set(
                "refresh_token:" + username,
                token,
                Duration.ofDays(7)
        );
    }

    public boolean isRefreshTokenValid(String username, String token) {
        String storedToken = redisTemplate.opsForValue()
                .get("refresh_token:" + username);

        return Objects.equals(storedToken, token);
    }

    public void deleteRefreshToken(String username) {
        redisTemplate.delete("refresh_token:" + username);
    }
}
