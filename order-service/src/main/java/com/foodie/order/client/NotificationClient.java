package com.foodie.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/notifications/send")
    Map<String, String> sendNotification(
            @RequestParam("userEmail") String userEmail,
            @RequestParam("message") String message,
            @RequestParam("orderId") Long orderId
    );
}
