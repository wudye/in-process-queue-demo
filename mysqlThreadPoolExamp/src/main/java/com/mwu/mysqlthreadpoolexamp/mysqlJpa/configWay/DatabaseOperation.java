package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay;



import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.Map;

/**
 * 数据库操作封装类
 */
public class DatabaseOperation {
    private OperationType operationType;
    private String tableName;
    private Object data;
    private Map<String, Object> conditions;
    private long timestamp;
    private String callbackId;

    public enum OperationType {
        INSERT, UPDATE, DELETE, SELECT, BATCH_INSERT, BATCH_UPDATE
    }

    public DatabaseOperation(OperationType operationType, String tableName, Object data) {
        this.operationType = operationType;
        this.tableName = tableName;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public OperationType getOperationType() { return operationType; }
    public void setOperationType(OperationType operationType) { this.operationType = operationType; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public Map<String, Object> getConditions() { return conditions; }
    public void setConditions(Map<String, Object> conditions) { this.conditions = conditions; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getCallbackId() { return callbackId; }
    public void setCallbackId(String callbackId) { this.callbackId = callbackId; }

    /**
     * 在消费者线程中执行数据库操作。
     * 简单支持对实体对象或实体集合的 persist/merge/remove。
     * 更复杂的基于条件的操作需由调用方实现（抛出异常以提示）。
     */
    public void execute(EntityManager em) {
        if (operationType == null) {
            throw new IllegalStateException("operationType is null");
        }

        switch (operationType) {
            case INSERT:
            case BATCH_INSERT:
                saveEntities(em);
                break;
            case UPDATE:
            case BATCH_UPDATE:
                mergeEntities(em);
                break;
            case DELETE:
                deleteEntities(em);
                break;
            case SELECT:
                throw new UnsupportedOperationException("SELECT not supported inside DatabaseOperation.execute; use repository/query logic.");
            default:
                throw new IllegalArgumentException("Unsupported operation type: " + operationType);
        }
    }

    private void saveEntities(EntityManager em) {
        if (data instanceof Collection) {
            for (Object obj : (Collection<?>) data) {
                em.persist(obj);
            }
        } else if (data != null) {
            em.persist(data);
        } else {
            throw new IllegalArgumentException("No data to insert");
        }
    }

    private void mergeEntities(EntityManager em) {
        if (data instanceof Collection) {
            for (Object obj : (Collection<?>) data) {
                em.merge(obj);
            }
        } else if (data != null) {
            em.merge(data);
        } else {
            throw new IllegalArgumentException("No data to update");
        }
    }

    private void deleteEntities(EntityManager em) {
        if (data instanceof Collection) {
            for (Object obj : (Collection<?>) data) {
                removeEntity(em, obj);
            }
        } else if (data != null) {
            removeEntity(em, data);
        } else if (conditions != null && !conditions.isEmpty()) {
            // 基于 conditions 的删除需要具体实现，提示调用方
            throw new UnsupportedOperationException("Delete by conditions is not implemented. Provide entity instance or implement condition-based delete.");
        } else {
            throw new IllegalArgumentException("No data or conditions to delete");
        }
    }

    private void removeEntity(EntityManager em, Object entity) {
        if (em.contains(entity)) {
            em.remove(entity);
        } else {
            Object merged = em.merge(entity);
            em.remove(merged);
        }
    }
}
