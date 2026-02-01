package com.example.observability.payment;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final MeterRegistry registry;
    private final Random random = new Random();

    public PaymentController(MeterRegistry registry) {
        this.registry = registry;
    }

    @PostMapping
    public String processPayment(@RequestBody PaymentRequest request) throws InterruptedException {
        log.info("Processing payment: {}", request.amount());

        // Simulate processing time
        Thread.sleep(random.nextInt(100));

        if (request.amount() < 0) {
            log.error("Invalid payment amount: {}", request.amount());
            registry.counter("payment.processed", "status", "validation_error").increment();
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        // Simulate failure
        if (random.nextInt(100) < 10) { // 10% failure
            log.error("Payment gateway timeout");
            registry.counter("payment.processed", "status", "failure").increment();
            throw new RuntimeException("Payment Gateway Timeout");
        }

        registry.counter("payment.processed", "status", "success").increment();
        log.info("Payment processed successfully");
        return "{\"status\": \"SUCCESS\"}";
    }

    public record PaymentRequest(double amount) {
    }
}
