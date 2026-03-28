package com.foodie.payment.dto;

import lombok.*;

public class PaymentDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentRequest {
        private Long orderId;
        private Double amount;
        private String paymentMethod; // CARD, UPI, COD
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentResponse {
        private Long paymentId;
        private Long orderId;
        private String status;
        private String transactionId;
        private String message;
    }
}
