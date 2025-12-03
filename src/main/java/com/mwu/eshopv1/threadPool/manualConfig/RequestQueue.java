package com.mwu.eshopv1.threadPool.manualConfig;


import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class RequestQueue  implements ApplicationRunner {


    /*
    使用 ArrayList 存储多个阻塞队列
每个队列都是 ArrayBlockingQueue<Request> 类型，容量为100
这种设计支持负载均衡，可以将请求分发到不同的队列
     */
    private List<ArrayBlockingQueue<Request>> queues = new ArrayList<>();
    @Override
    public void run(ApplicationArguments args) throws Exception {

        /*

        创建固定大小的线程池，包含10个工作线程
使用 Executors.newFixedThreadPool() 确保线程数量可控，避免资源耗尽
         */
        int workThread = 10;

        ExecutorService executorService = Executors.newFixedThreadPool(workThread);

        /*

        为每个工作线程创建独立的阻塞队列（容量100）
将队列与对应的处理线程绑定
所有队列统一管理在 queues 列表中
         */
        for (int i = 0; i < workThread; i++) {
            ArrayBlockingQueue<Request> queue = new ArrayBlockingQueue<>(100);
            executorService.submit(new RequestProcessorThread(queue));

            queues.add(queue);
        }

    }

    public ArrayBlockingQueue<Request> getQueue(int index) {
        return queues.get(index);
    }

    public int queueSize() {
        return queues.size();
    }
}
