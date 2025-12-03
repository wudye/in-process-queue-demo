package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.demo;

import com.mwu.eshopv1.entity.User;
import com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.BatchOperation;
import com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.DatabaseOperation;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.BlockingQueue;

/**
 * 用户异步服务 - 使用MySQL线程池进行CRUD操作
 */
@Service
public class UserAsyncService {
    
    private final BlockingQueue<DatabaseOperation> mysqlOperationQueue;
    private final BlockingQueue<BatchOperation> mysqlBatchQueue;
    
    public UserAsyncService(
            @Qualifier("mysqlOperationQueue") BlockingQueue<DatabaseOperation> mysqlOperationQueue,
            @Qualifier("mysqlBatchQueue") BlockingQueue<BatchOperation> mysqlBatchQueue) {
        this.mysqlOperationQueue = mysqlOperationQueue;
        this.mysqlBatchQueue = mysqlBatchQueue;
    }
    
    /**
     * 异步创建用户
     */
    public void createUserAsync(User user) {
        DatabaseOperation operation = new DatabaseOperation(
            DatabaseOperation.OperationType.INSERT,
            "users",
            user
        );
        mysqlOperationQueue.offer(operation);
        System.out.println("用户创建请求已提交: " + user.getUsername());
    }
    
    /**
     * 异步更新用户
     */
    public void updateUserAsync(User user) {
        DatabaseOperation operation = new DatabaseOperation(
            DatabaseOperation.OperationType.UPDATE,
            "users",
            user
        );
        mysqlOperationQueue.offer(operation);
        System.out.println("用户更新请求已提交: " + user.getUsername());
    }
    
    /**
     * 异步删除用户
     */
    public void deleteUserAsync(User user) {
        DatabaseOperation operation = new DatabaseOperation(
            DatabaseOperation.OperationType.DELETE,
            "users",
            user
        );
        mysqlOperationQueue.offer(operation);
        System.out.println("用户删除请求已提交: " + user.getUsername());
    }
    /**
     * 批量创建用户
     */
    public void batchCreateUsersAsync(List<User> users) {
        BatchOperation<User> batchOperation = new BatchOperation<>(
                DatabaseOperation.OperationType.BATCH_INSERT,
                "users",
                users
        );
        mysqlBatchQueue.offer(batchOperation);
        System.out.println("批量用户创建请求已提交，数量: " + users.size());
    }
    
    /**
     * 批量更新用户
     */
    public void batchUpdateUsersAsync(List<User> users) {
        BatchOperation<User> batchOperation = new BatchOperation<>(
            DatabaseOperation.OperationType.BATCH_UPDATE,
            "users",
            users
        );
        mysqlBatchQueue.offer(batchOperation);
        System.out.println("批量用户更新请求已提交，数量: " + users.size());
    }
    
    /**
     * 批量删除用户
     */
    public void batchDeleteUsersAsync(List<User> users) {
        BatchOperation<User> batchOperation = new BatchOperation<>(
            DatabaseOperation.OperationType.DELETE,
            "users",
            users
        );
        mysqlBatchQueue.offer(batchOperation);
        System.out.println("批量用户删除请求已提交，数量: " + users.size());
    }
}