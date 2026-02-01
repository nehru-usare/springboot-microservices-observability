package com.example.observability.user;

import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final MeterRegistry registry;
    private final Random random = new Random();

    public UserController(MeterRegistry registry) {
        this.registry = registry;
    }

    @GetMapping("/{id}")
    @Timed(value = "user.lookup", description = "Time taken to lookup user")
    public String getUser(@PathVariable String id) throws InterruptedException {
        log.info("Fetching user with id: {}", id);

        // Simulate random delay (latency)
        int delay = random.nextInt(200);
        if (random.nextInt(10) > 8) {
            delay = 1000 + random.nextInt(1000); // Occasional spike
            log.warn("High latency detected for user lookup: {}ms", delay);
        }
        Thread.sleep(delay);

        // Simulate random failure (error rate)
        if (random.nextInt(100) < 5) { // 5% failure rate
            log.error("Database connection failed for user: {}", id);
            throw new RuntimeException("DB Connection Timeout");
        }

        registry.counter("user.lookup.success").increment();
        return String.format("{\"id\": \"%s\", \"name\": \"User %s\", \"email\": \"user%s@example.com\"}", id, id, id);
    }
}
