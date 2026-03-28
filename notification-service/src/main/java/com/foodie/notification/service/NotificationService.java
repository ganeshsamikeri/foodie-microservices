package com.foodie.notification.service;

import com.foodie.notification.dto.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class NotificationService {

    // In-memory store — replace with DB or email (e.g. JavaMailSender) in production
    private final Map<String, List<NotificationEvent>> notificationStore = new ConcurrentHashMap<>();

    public void handleEvent(NotificationEvent event) {
        log.info("📬 Notification [{}] → {} | Order#{} | {}",
                event.getType(), event.getUserEmail(),
                event.getOrderId(), event.getMessage());

        // Store per user
        notificationStore
                .computeIfAbsent(event.getUserEmail(), k -> new ArrayList<>())
                .add(event);

        // 🔌 Plug in email here:
        // mailSender.send(buildEmail(event));
    }

    public List<NotificationEvent> getForUser(String userEmail) {
        return notificationStore.getOrDefault(userEmail, List.of());
    }
}
