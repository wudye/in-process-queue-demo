package com.mwu.eshopv1.threadPool.autoRedistemplate;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/*

RedisTemplate 本身在常用的 Lettuce 驱动下是线程安全的，可以在多个线程中共享；只要确保所用 Redis
客户端支持并发（Lettuce 原生支持，Jedis 需要连接池），就能把对 Redis 的操作封装成任务并提交给 ThreadPoolTaskExecutor 执行。
下面示例展示如何用你现有的 autoCinfigBatch executor 和 RedisTemplate 做异步缓存写入/读取，并包含基本的异常处理和可选的结果返回。
 */
@Service
public class RedisCacheService {

    private final ThreadPoolTaskExecutor executor;
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCacheService(
            @Qualifier("autoCinfigBatch") ThreadPoolTaskExecutor executor,
            RedisTemplate<String, Object> redisTemplate) {
        this.executor = executor;
        this.redisTemplate = redisTemplate;
    }

    // 异步写入，不阻塞调用线程
    public CompletableFuture<Void> putAsync(String key, Object value, long ttlSeconds) {
        return CompletableFuture.runAsync(() -> {
            try {
                redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
            } catch (Exception e) {
                // 记录/处理异常
                throw new RuntimeException("redis write failed", e);
            }
        }, executor);
    }

    // 异步读取，并返回结果
    public CompletableFuture<Object> getAsync(String key) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                throw new RuntimeException("redis read failed", e);
            }
        }, executor);
    }
}
