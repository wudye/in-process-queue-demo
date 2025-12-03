package com.mwu.eshopv1.threadPool.manualConfig;


import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

// 实现 Callable<Boolean> 接口而非 Runnable ，允许任务返回执行结果
public class RequestProcessorThread implements Callable<Map<Integer, String>> {
    private ArrayBlockingQueue<Request> queue;

    public RequestProcessorThread(ArrayBlockingQueue<Request> queue) {
        this.queue = queue;

    }

    @Override
    public Map<Integer, String> call() throws Exception {
        int processedCount = 0;

        try {
            while (true) {
                Request request = queue.poll(100, TimeUnit.MILLISECONDS);
                if (request != null) {
                    request.process();
                    processedCount++;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            // 正常的中断退出
        }
        Map<Integer, String> result = new HashMap<>() ;
        result.put(processedCount, "Completed normally");

        return result;
    }

}

/*

选择 Runnable 的情况
长时间运行的任务（如您的请求处理场景）
不需要返回结果的异步操作
简单的一次性任务
线程池执行，不关心任务结果
选择 Callable 的情况
需要计算结果的任务
需要知道执行状态的任务
可能抛出受检异常的复杂操作
Future 模式，需要获取异步执行结果

public class RequestProcessorThread implements Runnable {
    private final ArrayBlockingQueue<Request> queue;

    public RequestProcessorThread(ArrayBlockingQueue<Request> queue) {
        this.queue = queue;  // 修复构造函数bug
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Request request = queue.take();
                request.isProcessing();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}

*/