package com.foodie.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/api/payments/process")
    Map<String, Object> processPayment(
            @RequestParam("orderId") Long orderId,
            @RequestParam("amount") Double amount,
            @RequestParam("userEmail") String userEmail
    );
}
