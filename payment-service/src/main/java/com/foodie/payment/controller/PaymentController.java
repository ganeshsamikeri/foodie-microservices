package com.foodie.payment.controller;

import com.foodie.payment.dto.PaymentDtos.*;
import com.foodie.payment.model.Payment;
import com.foodie.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // ✅ Process payment — called by order-service via Feign or frontend
    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @RequestBody PaymentRequest request,
            @RequestHeader("X-Auth-User") String userEmail) {
        PaymentResponse response = paymentService.processPayment(request, userEmail);
        return ResponseEntity.ok(response);
    }

    // ✅ Get payment status by order id
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }

    // ✅ Get payment by payment id
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    // ✅ Get all payments for logged-in user
    @GetMapping("/my")
    public ResponseEntity<List<Payment>> getMyPayments(
            @RequestHeader("X-Auth-User") String userEmail) {
        return ResponseEntity.ok(paymentService.getMyPayments(userEmail));
    }

    // ✅ Internal endpoint — called by order-service Feign client
    @PostMapping("/internal/process")
    public PaymentResponse internalProcess(@RequestBody PaymentRequest request,
                                           @RequestParam String userEmail) {
        return paymentService.processPayment(request, userEmail);
    }
}
