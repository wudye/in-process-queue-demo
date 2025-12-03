package com.mwu.mysqlthreadpoolexamp.mysqlJpa.commonWay;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class MysqlAsyncConfig {

    @Value("${mysql.threadpool.core.size:5}")
    private int corePoolSize;

    @Value("${mysql.threadpool.max.size:10}")
    private int maxPoolSize;

    @Value("${mysql.queue.capacity:100}")
    private int queueCapacity;

    @Bean("mysqlWorkerExecutor")
    public Executor mysqlWorkerExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(corePoolSize);
        exec.setMaxPoolSize(maxPoolSize);
        exec.setQueueCapacity(queueCapacity);
        exec.setThreadNamePrefix("mysql-worker-");
        exec.setWaitForTasksToCompleteOnShutdown(true);
        exec.setAwaitTerminationSeconds(60);
        exec.initialize();
        return exec;
    }
}
