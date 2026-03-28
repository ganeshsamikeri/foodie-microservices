package com.foodie.payment.service;

import com.foodie.payment.dto.PaymentDtos.*;
import com.foodie.payment.model.Payment;
import com.foodie.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // ✅ Process payment (mock — always succeeds unless COD)
    public PaymentResponse processPayment(PaymentRequest request, String userEmail) {

        // Check not already paid
        paymentRepository.findByOrderId(request.getOrderId()).ifPresent(p -> {
            if ("SUCCESS".equals(p.getStatus())) {
                throw new RuntimeException("Order already paid");
            }
        });

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String status = "COD".equalsIgnoreCase(request.getPaymentMethod()) ? "PENDING" : "SUCCESS";

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .userEmail(userEmail)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .transactionId(transactionId)
                .status(status)
                .build();

        Payment saved = paymentRepository.save(payment);

        return PaymentResponse.builder()
                .paymentId(saved.getId())
                .orderId(saved.getOrderId())
                .status(saved.getStatus())
                .transactionId(transactionId)
                .message("SUCCESS".equals(status) ? "Payment successful" : "Cash on delivery confirmed")
                .build();
    }

    // ✅ Get payment by order id
    public Payment getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }

    // ✅ Get payment by payment id
    public Payment getById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + id));
    }

    // ✅ Get all payments for user
    public List<Payment> getMyPayments(String userEmail) {
        return paymentRepository.findByUserEmail(userEmail);
    }
}
