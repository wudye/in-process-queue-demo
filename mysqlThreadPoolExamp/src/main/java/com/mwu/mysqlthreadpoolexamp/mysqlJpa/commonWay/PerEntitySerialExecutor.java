package com.mwu.mysqlthreadpoolexamp.mysqlJpa.commonWay;


import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 简单实现：为每个 key 使用单线程 Executor。
 * 注意：生产环境需避免无限增长（可增加 idle 清理逻辑或使用 bounded map）。
 */
@Component
public class PerEntitySerialExecutor {

    private final ConcurrentHashMap<String, ExecutorService> executors = new ConcurrentHashMap<>();

    public void submit(String key, Runnable task) {
        ExecutorService exec = executors.computeIfAbsent(key, k -> Executors.newSingleThreadExecutor(r ->
                {
                    Thread t = new Thread(r);
                    t.setName("serial-exec-" + k);
                    return t;
                }
        ));
        exec.submit(task);
    }

    // 简单关闭方法（应用关闭时调用）
    public void shutdownNow() {
        executors.values().forEach(ExecutorService::shutdownNow);
    }
}
