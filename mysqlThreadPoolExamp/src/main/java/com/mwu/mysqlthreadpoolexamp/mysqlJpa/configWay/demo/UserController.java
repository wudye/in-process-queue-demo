package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.demo;

import com.mwu.eshopv1.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 用户控制器 - 演示异步CRUD操作
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserAsyncService userAsyncService;
    
    /**
     * 创建单个用户
     */
    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody User user) {
        userAsyncService.createUserAsync(user);
        return ResponseEntity.ok("用户创建请求已提交: " + user.getUsername());
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userAsyncService.updateUserAsync(user);
        return ResponseEntity.ok("用户更新请求已提交: " + user.getUsername());
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        userAsyncService.deleteUserAsync(user);
        return ResponseEntity.ok("用户删除请求已提交，ID: " + id);
    }
    
    /**
     * 批量创建用户
     */
    @PostMapping("/batch")
    public ResponseEntity<String> batchCreateUsers(@RequestBody List<User> users) {
        userAsyncService.batchCreateUsersAsync(users);
        return ResponseEntity.ok("批量用户创建请求已提交，数量: " + users.size());
    }
    
    /**
     * 批量更新用户
     */
    @PutMapping("/batch")
    public ResponseEntity<String> batchUpdateUsers(@RequestBody List<User> users) {
        userAsyncService.batchUpdateUsersAsync(users);
        return ResponseEntity.ok("批量用户更新请求已提交，数量: " + users.size());
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public ResponseEntity<String> batchDeleteUsers(@RequestBody List<Long> ids) {
        List<User> users = ids.stream()
            .map(id -> {
                User user = new User();
                user.setId(id);
                return user;
            })
            .toList();
        userAsyncService.batchDeleteUsersAsync(users);
        return ResponseEntity.ok("批量用户删除请求已提交，数量: " + ids.size());
    }
    
    /**
     * 演示接口 - 创建示例用户数据
     */
    @PostMapping("/demo")
    public ResponseEntity<String> createDemoUsers() {
        // 创建单个用户
        User user1 = new User("alice", "alice@example.com", 25);
        userAsyncService.createUserAsync(user1);
        
        User user2 = new User("bob", "bob@example.com", 30);
        userAsyncService.createUserAsync(user2);
        
        // 批量创建用户
        List<User> batchUsers = Arrays.asList(
            new User("charlie", "charlie@example.com", 28),
            new User("diana", "diana@example.com", 22),
            new User("eve", "eve@example.com", 35)
        );
        userAsyncService.batchCreateUsersAsync(batchUsers);
        
        return ResponseEntity.ok("演示数据创建完成：2个单用户 + 3个批量用户");
    }
}