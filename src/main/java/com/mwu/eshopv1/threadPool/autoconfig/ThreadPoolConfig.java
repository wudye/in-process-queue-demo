package com.mwu.eshopv1.threadPool.autoconfig;

import org.apache.coyote.Request;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Configuration
public class ThreadPoolConfig {

    @Value("${threadpool.worker.count:10}")
    private int workerCount;

    @Value("${threadpool.queue.capacity:100}")
    private int queueCapacity;

    @Value("${threadpool.core.size:10}")
    private int corePoolSize;

    @Value("${threadpool.max.size:20}")
    private int maxPoolSize;

    @Bean
    public List<BlockingQueue<Request>> requestQueues() {
        List<BlockingQueue<Request>> queues = new ArrayList<>();
        for (int i = 0; i < workerCount; i++) {
            queues.add(new ArrayBlockingQueue<>(queueCapacity));
        }
        return queues;
    }

    @Bean(name = "autoCinfigBatch")
    public ThreadPoolTaskExecutor requestProcessorExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(0); // 使用外部队列
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("request-processor-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }


}
