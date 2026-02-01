package com.example.observability.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class HeartbeatLogger {
    private static final Logger log = LoggerFactory.getLogger(HeartbeatLogger.class);

    @Scheduled(fixedRate = 30000)
    public void logHeartbeat() {
        log.info("Heartbeat: Payment Service is alive - {}", System.currentTimeMillis());
    }
}
