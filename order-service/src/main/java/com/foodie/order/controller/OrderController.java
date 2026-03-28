package com.foodie.order.controller;

import com.foodie.order.dto.OrderDtos.*;
import com.foodie.order.model.Order;
import com.foodie.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ✅ PLACE ORDER — POST /api/orders/place
    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(@RequestBody List<PlaceOrderRequest> items,
                                        Authentication auth) {
        String email = auth.getName();
        OrderResponseDTO response = orderService.placeOrder(items, email);
        return ResponseEntity.ok(Map.of(
            "message", "Order placed successfully",
            "orderId", response.getId(),
            "total", response.getTotalAmount()
        ));
    }

    // 📦 MY ORDERS — GET /api/orders/my-orders
    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDTO>> myOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.getMyOrders(auth.getName()));
    }

    // 🔍 GET ORDER BY ID — GET /api/orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrder(@PathVariable Long id,
                                                     Authentication auth) {
        return ResponseEntity.ok(orderService.getOrderById(id, auth.getName()));
    }

    // ❌ CANCEL ORDER — PUT /api/orders/cancel/{id}
    @PutMapping("/cancel/{orderId}")
    public ResponseEntity<OrderStatusUpdate> cancelOrder(@PathVariable Long orderId,
                                                         Authentication auth) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, auth.getName()));
    }

    // 🧪 TEST
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Orders API working ✅");
    }
}
