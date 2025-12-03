package com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.demo;

import com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.BatchOperation;
import com.mwu.mysqlthreadpoolexamp.mysqlJpa.configWay.DatabaseOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.BlockingQueue;

@RestController
public class QueueStatusController {

    @Autowired
    @Qualifier("mysqlOperationQueue")
    private BlockingQueue<DatabaseOperation> mysqlOperationQueue;

    @Autowired
    @Qualifier("mysqlBatchQueue")
    private BlockingQueue<BatchOperation> mysqlBatchQueue;

    @GetMapping("/queue/status")
    public Map<String, Object> getQueueStatus() {
        return Map.of(
                "mysqlOperationQueue", Map.of(
                        "size", mysqlOperationQueue.size(),
                        "remainingCapacity", mysqlOperationQueue.remainingCapacity()
                ),
                "mysqlBatchQueue", Map.of(
                        "size", mysqlBatchQueue.size(),
                        "remainingCapacity", mysqlBatchQueue.remainingCapacity()
                )
        );
    }
}
