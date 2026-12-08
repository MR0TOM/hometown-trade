package com.hometown.service.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存实现。hometown.cache.type=redis 时生效，可直接对接学校机房的 Redis 实例。
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "hometown.cache.type", havingValue = "redis")
public class RedisCacheServiceImpl implements CacheService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void set(String key, String value, long ttlSeconds) {
        redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
    }

    @Override
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    @Override
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
