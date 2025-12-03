package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.demo;

import com.mwu.eshopv1.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * CRUD操作演示
 */
@Component
public class CrudDemo implements CommandLineRunner {
    
    @Autowired
    private UserAsyncService userAsyncService;
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== MySQL JPA 线程池 CRUD 演示开始 ===");
        
        // 等待一下让线程池完全启动
        TimeUnit.SECONDS.sleep(2);
        
        // 1. 创建单个用户 (CREATE)
        System.out.println("\n1. 创建单个用户:");
        User user1 = new User("张三", "zhangsan@example.com", 25);
        userAsyncService.createUserAsync(user1);
        
        User user2 = new User("李四", "lisi@example.com", 30);
        userAsyncService.createUserAsync(user2);
        
        // 等待处理完成
        TimeUnit.SECONDS.sleep(1);
        
        // 2. 更新用户 (UPDATE)
        System.out.println("\n2. 更新用户:");
        user1.setAge(26);
        user1.setEmail("zhangsan_new@example.com");
        userAsyncService.updateUserAsync(user1);
        
        // 等待处理完成
        TimeUnit.SECONDS.sleep(1);
        
        // 3. 批量创建用户 (BATCH CREATE)
        System.out.println("\n3. 批量创建用户:");
        List<User> batchUsers = Arrays.asList(
            new User("王五", "wangwu@example.com", 28),
            new User("赵六", "zhaoliu@example.com", 32),
            new User("钱七", "qianqi@example.com", 27),
            new User("孙八", "sunba@example.com", 29),
            new User("周九", "zhoujiu@example.com", 31)
        );
        userAsyncService.batchCreateUsersAsync(batchUsers);
        
        // 等待批量处理完成
        TimeUnit.SECONDS.sleep(3);
        
        // 4. 批量更新用户 (BATCH UPDATE)
        System.out.println("\n4. 批量更新用户:");
        batchUsers.forEach(user -> user.setAge(user.getAge() + 1));
        userAsyncService.batchUpdateUsersAsync(batchUsers);
        
        // 等待批量更新完成
        TimeUnit.SECONDS.sleep(3);
        
        // 5. 删除单个用户 (DELETE)
        System.out.println("\n5. 删除单个用户:");
        userAsyncService.deleteUserAsync(user2);
        
        // 等待删除完成
        TimeUnit.SECONDS.sleep(1);
        
        // 6. 批量删除用户 (BATCH DELETE)
        System.out.println("\n6. 批量删除用户:");
        List<User> usersToDelete = batchUsers.subList(0, 2); // 删除前两个用户
        userAsyncService.batchDeleteUsersAsync(usersToDelete);
        
        // 等待批量删除完成
        TimeUnit.SECONDS.sleep(2);
        
        System.out.println("\n=== MySQL JPA 线程池 CRUD 演示完成 ===");
        System.out.println("所有操作已异步提交到线程池进行处理");
        System.out.println("请检查数据库中的users表查看结果");
    }
}