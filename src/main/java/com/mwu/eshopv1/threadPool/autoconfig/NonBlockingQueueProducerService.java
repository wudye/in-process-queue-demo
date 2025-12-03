package com.mwu.eshopv1.threadPool.autoconfig;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Queue;

@Service
public class NonBlockingQueueProducerService {

    private final Queue<String> queue;
    private final ObjectMapper mapper = new ObjectMapper();

    public NonBlockingQueueProducerService(@Qualifier("redisNonBlockingQueue") Queue<String> queue) {
        this.queue = queue;
    }

    // 将对象序列化为 JSON 并入队（非阻塞、无界队列通常总是返回 true）
    public boolean enqueue(Object payload) {
        try {
            String json = mapper.writeValueAsString(payload);
            return queue.offer(json);
        } catch (Exception e) {
            return false;
        }
    }
}
