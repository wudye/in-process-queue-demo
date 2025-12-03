package com.mwu.mysqlthreadpoolexamp.mysqlJpa.commonWay;


import com.mwu.eshopv1.entity.User;
import com.mwu.eshopv1.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAsyncServiceWithRetry {

    private static final Logger log = LoggerFactory.getLogger(UserAsyncServiceWithRetry.class);

    private final UserRepository userRepository;
    private final PerEntitySerialExecutor serialExecutor; // 用于按实体顺序提交（可选）

    public UserAsyncServiceWithRetry(UserRepository userRepository,
                                     PerEntitySerialExecutor serialExecutor) {
        this.userRepository = userRepository;
        this.serialExecutor = serialExecutor;
    }

    /**
     * 异步创建用户，最多重试 3 次，退避: 1s -> 2s -> 4s
     * 幂等通过业务唯一键（例如 email）做存在检查并在捕获重复键时容错
     */
    @Async("mysqlWorkerExecutor")
    @Retryable(value = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2))
    @Transactional
    public void createUserAsync(User user) {
        // 幂等先查（注意并发情况下仍需依赖唯一约束作为最终保障）
        boolean exists = userRepository.existsByEmail(user.getEmail());
        if (exists) {
            log.info("skip create, already exists: {}", user.getEmail());
            return;
        }

        try {
            userRepository.save(user); // 事务内写
        } catch (DataIntegrityViolationException ex) {
            // 处理唯一约束冲突（例如并发重复插入），认为已成功幂等
            log.warn("unique constraint violated while saving user {}, treat as ok", user.getEmail());
        }
    }

    /**
     * 重试耗尽的 Recover 方法。这里应持久化到 DLQ/failed_operations 表或触发告警。
     */
    @Recover
    public void recoverCreateUser(Exception e, User user) {
        // TODO: 写入 DLQ 表或发送告警/监控
        log.error("createUserAsync failed after retries for {}: {}", user.getEmail(), e.getMessage());
    }

    /**
     * 可选：按 Entity ID 串行处理，保证同一用户的操作按提交顺序执行
     */
    public void submitOrdered(String userId, Runnable task) {
        serialExecutor.submit(userId, task);
    }
}
