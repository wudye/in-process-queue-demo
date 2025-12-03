package com.mwu.eshopv1.threadPool.autoconfig;



import com.mwu.eshopv1.threadPool.autoconfig.RedisQueueWorker;
import org.springframework.stereotype.Service;

@Service
public class QueueProducerService {

    private final RedisQueueWorker queueWorker;

    public QueueProducerService(RedisQueueWorker queueWorker) {
        this.queueWorker = queueWorker;
    }

    public boolean enqueueObject(Object payload) {
        return queueWorker.offerToQueue(payload);
    }
}
