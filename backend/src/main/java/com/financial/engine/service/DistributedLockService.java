package com.financial.engine.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistributedLockService {

    private final StringRedisTemplate redisTemplate;

    public boolean acquireLock(String lockKey, String lockValue, long expireSeconds) {
        try {
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent("lock:" + lockKey, lockValue, Duration.ofSeconds(expireSeconds));
            return Boolean.TRUE.equals(success);
        } catch (Exception e) {
            log.warn("Redis lock unavailable, falling back to database pessimistic locking. Error: {}", e.getMessage());
            return true; // Fallback allowing database pessimistic lock
        }
    }

    public void releaseLock(String lockKey, String lockValue) {
        try {
            String currentValue = redisTemplate.opsForValue().get("lock:" + lockKey);
            if (lockValue.equals(currentValue)) {
                redisTemplate.delete("lock:" + lockKey);
            }
        } catch (Exception e) {
            log.warn("Error releasing Redis lock: {}", e.getMessage());
        }
    }
}
