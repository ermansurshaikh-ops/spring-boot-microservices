
package com.ecommerce.orderservice.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class IdempotencyService {

    private final RedisTemplate<String, Object> redisTemplate;

    public IdempotencyService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public IdempotencyRecord getRecord(String key) {
        Object value = redisTemplate.opsForValue().get(key);

        if (value instanceof IdempotencyRecord record) {
            return record;
        }

        return null;
    }

    public boolean markInProgress(String key, String fingerprint) {
        IdempotencyRecord record =
                new IdempotencyRecord(fingerprint, "PROCESSING", null);

        Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(key, record, Duration.ofMinutes(10));

        return Boolean.TRUE.equals(result);
    }

    public void saveResponse(String key, String fingerprint, Object response) {
        IdempotencyRecord record =
                new IdempotencyRecord(fingerprint, "COMPLETED", response);

        redisTemplate.opsForValue()
                .set(key, record, Duration.ofHours(24));
    }

    public void removeKey(String key) {
        redisTemplate.delete(key);
    }
}
