package com.mwu.mysqlthreadpoolexamp.mysqlJpa.commonWay;


import com.mwu.mysqlthreadpoolexamp.mysqlJpa.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 * 使用 EntityManager 手动分批 flush/clear 提高大批量写入性能
 */
@Service
public class UserBatchService {

    @PersistenceContext
    private EntityManager em;

    /**
     * 分批插入用户
     * @param users 待插入列表
     * @param batchSize 批次大小（建议与 hibernate.jdbc.batch_size 保持一致或成比例）
     */
    @Transactional
    public void batchInsert(List<User> users, int batchSize) {
        if (users == null || users.isEmpty()) return;
        int i = 0;
        for (User user : users) {
            em.persist(user);
            if (++i % batchSize == 0) {
                em.flush();
                em.clear();
            }
        }
        // flush remaining
        em.flush();
        em.clear();
    }
}

/*
必须在 JDBC 层允许批量（MySQL 常用 rewriteBatchedStatements=true）。
hibernate.jdbc.batch_size 控制每次发送到 DB 的批大小。
hibernate.order_inserts/order_updates 能把 SQL 排序以合并相同类型语句，提升批量效率。
使用 EntityManager#flush() 强制把当前持久化上下文写出到 DB，使用 clear() 释放已管理实体，避免内存增长。
批量写入时注意事务大小与 DB 事务日志：过大事务会导致回滚成本高，选择合适 batchSize（常见 20~100）。
 */