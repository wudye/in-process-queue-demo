package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Configuration
public class MysqlThreadPoolConfig {

    @Value("${mysql.threadpool.core.size:5}")
    private int mysqlCorePoolSize;

    @Value("${mysql.threadpool.max.size:10}")
    private int mysqlMaxPoolSize;

    @Value("${mysql.queue.capacity:500}")
    private int mysqlQueueCapacity;

    @Value("${mysql.batch.size:100}")
    private int batchSize;

    /**
     * MySQL操作专用的内存队列
     * 用于缓冲数据库操作请求
     */
    @Bean("mysqlOperationQueue")
    public BlockingQueue<DatabaseOperation> mysqlOperationQueue() {
        return new ArrayBlockingQueue<>(mysqlQueueCapacity);
    }

    /**
     * MySQL操作专用线程池
     * 针对数据库I/O操作优化
     */
    @Bean("mysqlWorkerExecutor")
    public ThreadPoolTaskExecutor mysqlWorkerExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(mysqlCorePoolSize);
        executor.setMaxPoolSize(mysqlMaxPoolSize);
        executor.setQueueCapacity(0); // 使用外部队列控制
        executor.setKeepAliveSeconds(120); // 数据库连接保持时间
        executor.setThreadNamePrefix("mysql-worker-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }

    /**
     * 批量操作队列
     * 用于收集批量插入/更新操作
     */
    @Bean("mysqlBatchQueue")
    public BlockingQueue<BatchOperation> mysqlBatchQueue() {
        return new ArrayBlockingQueue<>(batchSize);
    }

    /**
     * 批量操作线程池
     * 专门处理批量数据库操作
     */
    @Bean("mysqlBatchExecutor")
    public ThreadPoolTaskExecutor mysqlBatchExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2); // 批量操作通常不需要太多线程
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(0);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("mysql-batch-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(120);
        executor.initialize();
        return executor;
    }

    /**
     * 启动MySQL队列处理器
     */
    @Bean
    public ApplicationRunner mysqlQueueRunner(
            BlockingQueue<DatabaseOperation> mysqlOperationQueue,
            ThreadPoolTaskExecutor mysqlWorkerExecutor,
            BlockingQueue<BatchOperation> mysqlBatchQueue,
            ThreadPoolTaskExecutor mysqlBatchExecutor,
            TransactionTemplate transactionTemplate,
            EntityManagerFactory entityManagerFactory) {
        return args -> {
            for (int i = 0; i < mysqlCorePoolSize; i++) {
                mysqlWorkerExecutor.execute(new MysqlOperationProcessor(mysqlOperationQueue, transactionTemplate, entityManagerFactory));
            }
            for (int i = 0; i < 2; i++) {
                mysqlBatchExecutor.execute(new MysqlBatchProcessor(mysqlBatchQueue, transactionTemplate, entityManagerFactory, batchSize, 2000));
            }
        };
    }

}
