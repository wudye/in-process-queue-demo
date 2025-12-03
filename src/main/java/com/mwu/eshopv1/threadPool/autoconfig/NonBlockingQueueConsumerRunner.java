package com.mwu.eshopv1.threadPool.autoconfig;


import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.Queue;

@Component
public class NonBlockingQueueConsumerRunner {

    private final Queue<String> queue;
    private final ThreadPoolTaskExecutor executor;
    private final StringRedisTemplate redisTemplate;

    public NonBlockingQueueConsumerRunner(
            @Qualifier("redisNonBlockingQueue") Queue<String> queue,
            @Qualifier("autoConfigSingle") ThreadPoolTaskExecutor executor,
            StringRedisTemplate redisTemplate) {
        this.queue = queue;
        this.executor = executor;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void start() {
        // 启动一个后台线程持续轮询消费
        executor.execute(this::consumeLoop);
    }

    private void consumeLoop() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String item = queue.poll(); // 非阻塞取，取不到返回 null
                if (item == null) {
                    Thread.sleep(200); // 空转退避，避免 CPU 飙高
                    continue;
                }
                try {
                    // 处理消息：示例写入 Redis 列表
                    redisTemplate.opsForList().rightPush("myRedisQueue", item);
                } catch (Exception ex) {
                    // 处理异常：可记录、重试或放回队列
                    ex.printStackTrace();
                }
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
