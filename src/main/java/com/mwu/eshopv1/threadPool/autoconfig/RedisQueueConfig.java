package com.mwu.eshopv1.threadPool.autoconfig;


import org.apache.coyote.Request;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;

/*

一般情况下优先选择有界的阻塞队列（BlockingQueue）。简要决策要点：
使用阻塞队列（推荐场景）
需要内存/流量控制（防止 OOM）：有界队列能自然做背压。
生产者在队满时应等待或被拒绝：例如使用 ArrayBlockingQueue、LinkedBlockingQueue、或 SynchronousQueue（直接交付）。
实现简单：消费者可用 take() 阻塞等待，无需轮询和 sleep，资源使用更稳健。
大多数典型的生产者-消费者场景首选。
使用非阻塞队列（ConcurrentLinkedQueue 等）（何时用）
追求极低延迟和高并发，且能接受无界增长或能在外部做流控。
有专门的速率限制/回压策略（比如信号量、令牌桶、上游拒绝）或短期内能快速消费完。
需要自己实现空转退避、内存监控和溢出处理。
折中与最佳实践
默认：用有界 BlockingQueue（容量按 QPS/消费吞吐调优）。
想避免轮询且需高吞吐可用 LinkedBlockingQueue + 多消费者线程池。
需要“立即配对传输”用 SynchronousQueue。
若用非阻塞队列，应配合限流（Semaphore/RateLimiter）、监控与降级策略。
考虑使用 ThreadPoolTaskExecutor 启动消费者线程并在 @PreDestroy/优雅关闭时停止。
结论：大多数场景使用有界阻塞队列；只有在有明确流控方案且追求极限性能时才选非阻塞队列。
 */


@Configuration
public class RedisQueueConfig {


    @Value("${thread.pool.core.size:4} ")
    private int corePoolSize;

    @Value("${queue.capacity:1000}")
    private int queueCapacity;


    /*

    Java 的 BlockingQueue 提供阻塞（blocking）操作，用于在生产者/消费者之间做线程级别的同步协调：
put(E)：若队列已满，阻塞直到有空间。
take()：若队列为空，阻塞直到有元素。
offer(E)：非阻塞，队列满时立即返回 false。
offer(E, timeout, unit) / poll(timeout, unit)：带超时的阻塞，超时后返回。
注意：这只是同一 JVM 内的线程同步与流控，不是分布式同步。若想“零容量、每次必须配对传输”，可用 SynchronousQueue（特殊阻塞队列）。

// java
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class BlockingQueueDemo {
    public static void main(String[] args) throws Exception {
        BlockingQueue<String> q = new ArrayBlockingQueue<>(1);

        // 非阻塞入队：队满时立即返回 false
        boolean ok = q.offer("a"); // true
        boolean ok2 = q.offer("b"); // false (队已满)

        // 阻塞入队：若满则阻塞直到有空间或被中断
        new Thread(() -> {
            try {
                q.put("b"); // 会等待直到 take() 释放空间
            } catch (InterruptedException ignored) {}
        }).start();

        // 带超时入队：等待最多 2 秒
        boolean ok3 = q.offer("c", 2, TimeUnit.SECONDS);

        // 阻塞取队：若空则等待直到有元素
        String item = q.take();
    }
}

     */
    @Bean
    public BlockingQueue<String> redisMemoryQueue() {
        // 单队列设计，用于Redis消息缓冲
        // 根据QPS与吞吐量调整容量
        return new ArrayBlockingQueue<>(1000);
    }


    // 非阻塞队列（无锁、进程内异步处理）：适合高并发但需自行处理回压/容量控制
    /*
    阻塞队列（同步阻塞）: Java 提供 BlockingQueue（如 ArrayBlockingQueue、LinkedBlockingQueue）。生产者在满时可以阻塞，消费者在空时阻塞。
非阻塞队列（异步/无锁）: 使用 ConcurrentLinkedQueue、LinkedTransferQueue 等，入队/出队为非阻塞操作。
异步行为由消费者线程/Executor 实现（消费逻辑放在独立线程中），而不是队列类型本身“变成异步”
     */
    @Bean
    public Queue<String> redisNonBlockingQueue() {
        return new ConcurrentLinkedQueue<>();
    }

    @Bean(name="autoConfigSingle")
    public ThreadPoolTaskExecutor redisWorkerExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(4);
        exec.setMaxPoolSize(8);
        exec.setQueueCapacity(0); // 工作由外部 BlockingQueue 控制
        exec.setKeepAliveSeconds(60);
        exec.setThreadNamePrefix("redis-worker-");
        exec.initialize();
        return exec;
    }


}
