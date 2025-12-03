package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.transaction.support.TransactionTemplate;


import java.util.concurrent.BlockingQueue;

public class MysqlOperationProcessor implements Runnable {

    private final BlockingQueue<DatabaseOperation> queue;
    private final TransactionTemplate txTemplate;
    private final EntityManagerFactory emf;
    private volatile boolean running = true;

    public MysqlOperationProcessor(BlockingQueue<DatabaseOperation> queue,
                                   TransactionTemplate txTemplate,
                                   EntityManagerFactory emf) {
        this.queue = queue;
        this.txTemplate = txTemplate;
        this.emf = emf;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                DatabaseOperation op = queue.take(); // 阻塞等待
                txTemplate.execute(status -> {
                    EntityManager em = emf.createEntityManager();
                    try {
                        op.execute(em); // 假设 DatabaseOperation 提供 execute(EntityManager)
                        em.flush();
                    } finally {
                        em.close();
                    }
                    return null;
                });
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                // 记录/重试/降级等
                ex.printStackTrace();
            }
        }
    }
}
