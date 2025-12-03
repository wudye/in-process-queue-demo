package com.mwu.eshopv1.memoryQueue;

// java
import java.util.*;
import java.util.concurrent.*;

public class MemoryQueueExample {
    static class Item { String k; String v; Item(String k, String v){this.k=k;this.v=v;} }
    public static void main(String[] args) {
        BlockingQueue<Item> queue = new LinkedBlockingQueue<>(1000); // 有界回压
        ScheduledExecutorService consumerExec = Executors.newSingleThreadScheduledExecutor();
        // 定时批量消费
        consumerExec.scheduleAtFixedRate(() -> {
            List<Item> batch = new ArrayList<>();
            queue.drainTo(batch, 100); // 最多 100 条为一批
            if (!batch.isEmpty()) {
                // TODO: 使用 Redis pipeline 或 RedisTemplate 批量写入
                System.out.println("flush batch size=" + batch.size());
            }
        }, 0, 200, TimeUnit.MILLISECONDS); // 每 200ms 或到达阈值时刷写

        // 模拟生产者
        ExecutorService producers = Executors.newFixedThreadPool(4);
        for (int i=0;i<4;i++){
            producers.submit(() -> {
                for (int j=0;j<500;j++){
                    try {
                        queue.put(new Item("k"+j, "v"+j)); // 阻塞式放入，提供背压
                    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            });
        }
    }
}
