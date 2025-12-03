package com.mwu.eshopv1.threadPool.autoconfig;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/nbqueue")
public class NonBlockingQueueController {

    private final NonBlockingQueueProducerService producer;

    public NonBlockingQueueController(NonBlockingQueueProducerService producer) {
        this.producer = producer;
    }

    @PostMapping("/push")
    public ResponseEntity<String> push(@RequestBody Object payload) {
        boolean ok = producer.enqueue(payload);
        return ok ? ResponseEntity.ok("enqueued") : ResponseEntity.status(500).body("enqueue failed");
    }
}
