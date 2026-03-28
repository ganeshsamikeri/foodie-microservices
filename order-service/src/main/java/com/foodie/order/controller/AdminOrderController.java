package com.foodie.order.controller;

import com.foodie.order.dto.OrderDtos.OrderStatusUpdate;
import com.foodie.order.model.Order;
import com.foodie.order.service.OrderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ✅ GET ALL ORDERS
    @GetMapping("/all")
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // ✅ UPDATE ORDER STATUS
    @PutMapping("/{id}/status")
    public OrderStatusUpdate updateStatus(@PathVariable Long id,
                                          @RequestParam String status) {
        return orderService.updateStatus(id, status);
    }

    // ✅ CANCEL ORDER
    @PutMapping("/{id}/cancel")
    public OrderStatusUpdate cancelOrder(@PathVariable Long id) {
        return orderService.adminCancelOrder(id);
    }

    // ✅ DASHBOARD STATS
    @GetMapping("/dashboard")
    public Map<String, Object> dashboardStats() {
        return orderService.getDashboardStats();
    }
}
