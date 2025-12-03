package com.mwu.eshopv1.threadPool.autoRedistemplate;

import com.mwu.eshopv1.threadPool.autoRedistemplate.RedisCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/cache")
public class RedisCacheController {
    private final Logger log = LoggerFactory.getLogger(RedisCacheController.class);
    private final RedisCacheService cacheService;

    public RedisCacheController(RedisCacheService cacheService) {
        this.cacheService = cacheService;
    }

    // 非阻塞写入：立即返回 202，后台写入
    @PostMapping("/put")
    public ResponseEntity<String> put(
            @RequestParam String key,
            @RequestParam String value,
            @RequestParam(required = false, defaultValue = "3600") long ttlSeconds) {

        cacheService.putAsync(key, value, ttlSeconds)
                .whenComplete((v, ex) -> {
                    if (ex != null) {
                        log.error("异步写入失败 key={}", key, ex);
                    } else {
                        log.info("异步写入成功 key={}", key);
                    }
                });

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("queued");
    }

    // 阻塞读取：等待异步结果并返回（示例用 join，生产可用非阻塞返回或超时处理）
    @GetMapping("/get")
    public ResponseEntity<Object> get(@RequestParam String key) {
        try {
            Object val = cacheService.getAsync(key).join(); // 可换成 get(timeout, unit) 做超时
            if (val == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("not found");
            }
            return ResponseEntity.ok(val);
        } catch (Exception e) {
            log.error("读取失败 key={}", key, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error");
        }
    }

    // 非阻塞读取示例：返回任务 id 或立即回复并在完成时做处理
    @GetMapping("/get-async")
    public ResponseEntity<String> getAsync(@RequestParam String key) {
        CompletableFuture<Object> future = cacheService.getAsync(key);
        future.thenAccept(value -> log.info("异步读取完成 key={} value={}", key, value));
        return ResponseEntity.accepted().body("reading");
    }
}
