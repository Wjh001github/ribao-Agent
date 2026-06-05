package com.bisp.base.core.redis;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
public class LocalAndRedisCacheService {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    // 本地缓存（一级缓存）
    private final Cache<String, Object> localCache = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build();

    public Object get(String key) {
        // 先查本地缓存
        Object value = localCache.getIfPresent(key);
        if (value != null) {
            return value;
        }

        // 再查 Redis 缓存
        value = redisTemplate.opsForValue().get(key);
        if (value != null) {
            // 写入本地缓存
            localCache.put(key, value);
            return value;
        }

        // 如果都没有，说明缓存失效，需要加锁从数据库加载
        synchronized (this) {
            value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                // 从数据库加载数据
                value = loadDataFromDB(key);
                // 写入 Redis 和本地缓存
                redisTemplate.opsForValue().set(key, value, 30 * 60 + ThreadLocalRandom.current().nextInt(0, 300), TimeUnit.SECONDS);
                localCache.put(key, value);
            }
        }

        return value;
    }

    private Object loadDataFromDB(String key) {
        // 模拟从数据库加载数据
        return "DataFromDB:" + key;
    }
}
