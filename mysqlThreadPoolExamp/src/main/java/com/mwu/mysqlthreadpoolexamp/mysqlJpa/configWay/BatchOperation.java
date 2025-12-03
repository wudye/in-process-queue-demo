package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay;


import jakarta.persistence.EntityManager;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 批量数据库操作封装类
 */
@Getter
@Setter
public class BatchOperation<T> {
    private DatabaseOperation.OperationType operationType;
    private String tableName;
    private List<T> dataList;
    private long timestamp;
    private String callbackId;

    public BatchOperation(DatabaseOperation.OperationType operationType, String tableName, List<T> dataList) {
        this.operationType = operationType;
        this.tableName = tableName;
        this.dataList = dataList;
        this.timestamp = System.currentTimeMillis();
    }


    /**
     * 在消费者线程中执行批量操作。
     * 支持 INSERT/UPDATE/DELETE 等常见类型。复杂条件操作需由调用方实现或扩展此类。
     */
    public void execute(EntityManager em) {
        if (operationType == null) {
            throw new IllegalStateException("operationType is null");
        }
        if (dataList == null || dataList.isEmpty()) {
            throw new IllegalArgumentException("dataList is null or empty");
        }

        final int FLUSH_THRESHOLD = 50;
        int i = 0;

        switch (operationType) {
            case INSERT:
            case BATCH_INSERT:
                for (Object obj : dataList) {
                    em.persist(obj);
                    if (++i % FLUSH_THRESHOLD == 0) {
                        em.flush();
                        em.clear();
                    }
                }
                em.flush();
                em.clear();
                break;

            case UPDATE:
            case BATCH_UPDATE:
                for (Object obj : dataList) {
                    em.merge(obj);
                    if (++i % FLUSH_THRESHOLD == 0) {
                        em.flush();
                        em.clear();
                    }
                }
                em.flush();
                em.clear();
                break;

            case DELETE:
                for (Object obj : dataList) {
                    removeEntity(em, obj);
                    if (++i % FLUSH_THRESHOLD == 0) {
                        em.flush();
                        em.clear();
                    }
                }
                em.flush();
                em.clear();
                break;

            default:
                throw new UnsupportedOperationException("Unsupported operation type for BatchOperation: " + operationType);
        }
    }

    private void removeEntity(EntityManager em, Object entity) {
        if (entity == null) return;
        if (em.contains(entity)) {
            em.remove(entity);
        } else {
            Object merged = em.merge(entity);
            em.remove(merged);
        }
    }
}
