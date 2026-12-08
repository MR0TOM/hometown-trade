package com.hometown.service.cache;

/**
 * 轻量缓存抽象：验证码、热点商品、登录黑名单等都走这里。
 * 默认使用本地内存实现（hometown.cache.type=local），切换 Redis 只需改配置。
 */
public interface CacheService {

    void set(String key, String value, long ttlSeconds);

    String get(String key);

    void delete(String key);

    boolean exists(String key);
}