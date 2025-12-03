package com.mwu.mysqlthreadpoolexamp.mysqlJpa.commonWay;



import com.mwu.eshopv1.entity.User;
import com.mwu.eshopv1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
示例服务：`src/main/java/com/mwu/eshopv1/threadPool/autoconfig/mysqlJpa/demo/UserAsyncService.java`
说明：使用 \@Async 指定线程池，\@Transactional 保证每个异步调用有独立事务和 EntityManager。


 */
@Service
public class UserAsyncServiceCommon {

    @Autowired
    private UserRepository userRepository;

    @Async("mysqlWorkerExecutor")
    @Transactional
    public void createUserAsync(User user) {
        userRepository.save(user);
    }

    @Async("mysqlWorkerExecutor")
    @Transactional
    public void updateUserAsync(User user) {
        userRepository.save(user);
    }

    @Async("mysqlWorkerExecutor")
    @Transactional
    public void deleteUserAsync(User user) {
        userRepository.delete(user);
    }

    @Async("mysqlWorkerExecutor")
    @Transactional
    public void batchCreateUsersAsync(List<User> users) {
        userRepository.saveAll(users);
        // 如果数据量非常大，考虑分批调用并在每批后 flush/clear（在 Repository 层或使用 EntityManager）
    }
}
