package com.foodie.order.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class OrderItemDTO {
        private Long foodId;
        private String foodName;
        private Double price;
        private Integer quantity;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class OrderResponseDTO {
        private Long id;
        private String status;
        private Double totalAmount;
        private LocalDateTime createdAt;
        private Boolean cancelled;
        private List<OrderItemDTO> items;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class OrderStatusUpdate {
        private Long orderId;
        private String status;
        private String userEmail;
    }

    @Data @AllArgsConstructor
    public static class ReorderResponseDTO {
        private Long newOrderId;
        private List<String> skippedItems;
        private String message;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PlaceOrderRequest {
        private Long foodId;
        private String foodName;
        private Double price;
        private Integer quantity;
    }
}
