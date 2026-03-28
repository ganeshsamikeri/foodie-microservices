package com.foodie.notification.controller;

import com.foodie.notification.dto.NotificationEvent;
import com.foodie.notification.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ✅ Internal — called by order-service Feign client when order status changes
    @PostMapping("/internal/send")
    public ResponseEntity<String> receiveEvent(@RequestBody NotificationEvent event) {
        notificationService.handleEvent(event);
        return ResponseEntity.ok("Notification processed");
    }

    // ✅ USER — get own notifications (via gateway with X-Auth-User header)
    @GetMapping("/my")
    public ResponseEntity<List<NotificationEvent>> getMyNotifications(
            @RequestHeader("X-Auth-User") String userEmail) {
        return ResponseEntity.ok(notificationService.getForUser(userEmail));
    }

    // ✅ Health
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("✅ Notification Service is running");
    }
}
