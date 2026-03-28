package com.foodie.notification.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationEvent {
    private String userEmail;
    private String orderId;
    private String status;
    private String message;
    private String type; // ORDER_PLACED, ORDER_CANCELLED, STATUS_UPDATED, PAYMENT_SUCCESS
}
