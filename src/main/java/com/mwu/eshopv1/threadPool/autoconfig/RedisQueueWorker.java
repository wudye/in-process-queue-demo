package com.mwu.eshopv1.threadPool.autoconfig;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/*
持久化/可靠性：本地 BlockingQueue 是内存且进程内，进程故障会丢失；Kafka 是分布式持久化，容错与重放。
可伸缩性：本地队列只在单节点进程内，Kafka 可跨进程/机器水平扩展，支持大量吞吐与分区。
消费模型：本地队列通常是一组线程消费；Kafka 支持消费者组、offset 管理和并行分区消费。
顺序性：本地队列天然全序（单队列）；Kafka 提供按分区顺序保证。
语义：Kafka 可做 at-least-once / 可配置的 exactly-once（靠事务），本地队列需自行实现重试/幂等。
运维复杂度：本地队列简单、零运维；Kafka 需要部署/监控/运维。
使用场景：本地队列适合同进程内异步解耦与低运维需求；跨进程、高可靠、事件流/审计、异步重放等用 Kafka。
 */
@Component
public class RedisQueueWorker {

    private final BlockingQueue<String> queue;
    private final StringRedisTemplate redisTemplate;
    private final ThreadPoolTaskExecutor executor;
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    public RedisQueueWorker(BlockingQueue<String> queue,
                            StringRedisTemplate redisTemplate,
                           @Qualifier("autoConfigSingle") ThreadPoolTaskExecutor executor) {
        this.queue = queue;
        this.redisTemplate = redisTemplate;
        this.executor = executor;
    }

    @PostConstruct
    public void startWorkers() {
        int workers = 4; // 可配置
        for (int i = 0; i < workers; i++) {
            executor.execute(this::consumeLoop);
        }
    }

    private void consumeLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                String payload = queue.take(); // 阻塞等待
                // 直接存入 Redis 列表，或按需序列化
                redisTemplate.opsForList().rightPush("myRedisQueue", payload);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                // 处理 Redis 写入异常：重试、落地日志或备用存储
                // 简短示例：打印或记录
                ex.printStackTrace();
            }
        }
    }

    /*

    生产者侧（当前代码）用 queue.offer(json)：这是非阻塞的、立即返回（同步调用，但不等待消费）。如果队列已满会返回 false。
消费者侧：在 @PostConstruct 中通过 ThreadPoolTaskExecutor 启动的线程异步消费（consumeLoop 在其它线程里运行），并把数据写入 Redis——因此写 Redis 的动作是异步于生产者的。
可选的行为（如何改为同步 / 获取确认）：
要让生产者阻塞直到入队成功：用 queue.put(json) 或 queue.offer(json, timeout, unit)（会阻塞或带超时）。
要让生产者在消息被写入 Redis 后才返回（获取「写入确认」）：可以把写 Redis 的动作提交到 executor 并返回一个 Future / CompletableFuture，等待其完成
     */
    // 简单的入队方法（可以放在 Producer 服务中）
    public boolean offerToQueue(Object obj) {
        try {
            String json = mapper.writeValueAsString(obj);
            return queue.offer(json); // 非阻塞入队
        } catch (Exception e) {
            return false;
        }
    }


    /*
    要让生产者阻塞直到入队成功：用 queue.put(json) 或 queue.offer(json, timeout, unit)（会阻塞或带超时）。
要让生产者在消息被写入 Redis 后才返回（获取「写入确认」）：可以把写 Redis 的动作提交到 executor 并返回一个 Future / CompletableFuture，等待其完成。
     */

    // 阻塞直到入队成功（会响应中断）
    public boolean blockingPut(Object obj) {
        try {
            String json = mapper.writeValueAsString(obj);
            queue.put(json); // 阻塞直到成功或被中断
            return true;
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // 带超时的入队，超时则返回 false
    public boolean offerWithTimeout(Object obj, long timeout, TimeUnit unit) {
        try {
            String json = mapper.writeValueAsString(obj);
            return queue.offer(json, timeout, unit);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // 将写 Redis 的工作提交到 executor，并返回一个 CompletableFuture，
    // 调用方可以等待该 future 来获取“写入确认”
    public CompletableFuture<Boolean> enqueueWithAck(Object obj) {
        try {
            String json = mapper.writeValueAsString(obj);
            // 直接提交到 executor，任务完成时 future 完成
            return CompletableFuture.supplyAsync(() -> {
                try {
                    redisTemplate.opsForList().rightPush("myRedisQueue", json);
                    return true;
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return false;
                }
            }, executor);
        } catch (Exception e) {
            return CompletableFuture.completedFuture(false);
        }
    }
}
