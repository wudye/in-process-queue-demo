package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.demo;

import com.mwu.eshopv1.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataImportService {

    @Autowired
    private UserAsyncService userAsyncService;

    public void importUsersFromExcel(List<User> users) {
        // 分批处理，避免内存溢出
        int batchSize = 100;
        for (int i = 0; i < users.size(); i += batchSize) {
            List<User> batch = users.subList(i, Math.min(i + batchSize, users.size()));
            userAsyncService.batchCreateUsersAsync(batch);
        }
    }
}
