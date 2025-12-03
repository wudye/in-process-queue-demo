package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.transaction.support.TransactionTemplate;


import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class MysqlBatchProcessor implements Runnable {

    private final BlockingQueue<BatchOperation> queue;
    private final TransactionTemplate txTemplate;
    private final EntityManagerFactory emf;
    private final int batchSize;
    private final long flushIntervalMs;
    private volatile boolean running = true;

    public MysqlBatchProcessor(BlockingQueue<BatchOperation> queue,
                               TransactionTemplate txTemplate,
                               EntityManagerFactory emf,
                               int batchSize,
                               long flushIntervalMs) {
        this.queue = queue;
        this.txTemplate = txTemplate;
        this.emf = emf;
        this.batchSize = batchSize;
        this.flushIntervalMs = flushIntervalMs;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        List<BatchOperation> buffer = new ArrayList<>(batchSize);
        Instant lastFlush = Instant.now();
        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                BatchOperation op = queue.poll(200, TimeUnit.MILLISECONDS);
                if (op != null) {
                    buffer.add(op);
                }
                boolean sizeReached = buffer.size() >= batchSize;
                boolean timeReached = Duration.between(lastFlush, Instant.now()).toMillis() >= flushIntervalMs;
                if ((sizeReached || timeReached) && !buffer.isEmpty()) {
                    List<BatchOperation> toFlush = new ArrayList<>(buffer);
                    buffer.clear();
                    lastFlush = Instant.now();
                    try {
                        txTemplate.execute(status -> {
                            EntityManager em = emf.createEntityManager();
                            try {
                                int i = 0;
                                for (BatchOperation bo : toFlush) {
                                    bo.execute(em); // 假设 BatchOperation 提供 execute(EntityManager)
                                    if (++i % 50 == 0) {
                                        em.flush();
                                        em.clear();
                                    }
                                }
                                em.flush();
                                em.clear();
                            } finally {
                                em.close();
                            }
                            return null;
                        });
                    } catch (Exception e) {
                        // 处理失败：重试或落地
                        e.printStackTrace();
                    }
                }
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
