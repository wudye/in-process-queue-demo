package com.mwu.eshopv1.threadPool.autoconfig;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/queue")
public class QueueController {

    private final QueueProducerService producer;

    public QueueController(QueueProducerService producer) {
        this.producer = producer;
    }

    @PostMapping("/push")
    public ResponseEntity<String> push(@RequestBody Object payload) {
        boolean ok = producer.enqueueObject(payload);
        return ok ? ResponseEntity.ok("enqueued") : ResponseEntity.status(503).body("queue full");
    }
}
