package com.example.observability.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping({ "/orders", "/orders/" })
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final RestTemplate restTemplate;

    public OrderController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @org.springframework.beans.factory.annotation.Value("${services.user.url:http://localhost:8081}")
    private String userServiceUrl;

    @org.springframework.beans.factory.annotation.Value("${services.payment.url:http://localhost:8083}")
    private String paymentServiceUrl;

    @org.springframework.beans.factory.annotation.Value("${services.notification.url:http://localhost:8084}")
    private String notificationServiceUrl;

    @PostMapping
    public String createOrder(@RequestBody OrderRequest request) {
        log.info("Processing order for user: {}", request.userId());

        // Call User Service
        String userUrl = userServiceUrl + "/users/" + request.userId();
        log.info("Calling User Service: {}", userUrl);
        String user = restTemplate.getForObject(userUrl, String.class);
        log.info("User found: {}", user);

        // Call Payment Service
        String paymentUrl = paymentServiceUrl + "/payments";
        log.info("Calling Payment Service: {}", paymentUrl);
        String payment = restTemplate.postForObject(paymentUrl, new PaymentRequest(request.amount()), String.class);
        log.info("Payment result: {}", payment);

        // Call Notification Service (Fire and Forget)
        try {
            String notificationUrl = notificationServiceUrl + "/notifications";
            restTemplate.postForObject(notificationUrl,
                    new NotificationRequest(request.userId(), "Order placed successfully"), String.class);
            log.info("Notification sent");
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
        }

        return String.format("{\"status\": \"ORDER_PLACED\", \"orderId\": \"%s\"}", System.currentTimeMillis());
    }

    public record OrderRequest(String userId, double amount) {
    }

    public record PaymentRequest(double amount) {
    }

    public record NotificationRequest(String userId, String message) {
    }
}
