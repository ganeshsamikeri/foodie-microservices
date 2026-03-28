package com.foodie.order.service;

import com.foodie.order.client.NotificationClient;
import com.foodie.order.client.PaymentClient;
import com.foodie.order.dto.OrderDtos.*;
import com.foodie.order.model.Order;
import com.foodie.order.model.OrderItem;
import com.foodie.order.repository.OrderItemRepository;
import com.foodie.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentClient paymentClient;
    private final NotificationClient notificationClient;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        PaymentClient paymentClient,
                        NotificationClient notificationClient) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentClient = paymentClient;
        this.notificationClient = notificationClient;
    }

    @Transactional
    public OrderResponseDTO placeOrder(List<PlaceOrderRequest> items, String email) {
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("Order items cannot be empty");
        }

        Order order = new Order();
        order.setUserEmail(email.toLowerCase().trim());
        order.setOrderStatus("PLACED");
        order.setTotalAmount(0.0);
        Order saved = orderRepository.save(order);

        double total = 0;
        for (PlaceOrderRequest req : items) {
            OrderItem item = new OrderItem();
            item.setOrder(saved);
            item.setFoodId(req.getFoodId());
            item.setFoodName(req.getFoodName());
            item.setQuantity(req.getQuantity());
            item.setPrice(req.getPrice());
            orderItemRepository.save(item);
            saved.getItems().add(item);
            total += req.getPrice() * req.getQuantity();
        }
        saved.setTotalAmount(total);
        orderRepository.save(saved);

        // Call payment-service via Feign
        try {
            paymentClient.processPayment(saved.getId(), total, email);
        } catch (Exception e) {
            log.warn("Payment service unavailable, order placed without payment: {}", e.getMessage());
        }

        // Call notification-service via Feign
        try {
            notificationClient.sendNotification(email,
                    "Your order #" + saved.getId() + " has been placed! Total: ₹" + total,
                    saved.getId());
        } catch (Exception e) {
            log.warn("Notification service unavailable: {}", e.getMessage());
        }

        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getMyOrders(String email) {
        return orderRepository.findOrdersWithItems(email.toLowerCase().trim())
                .stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id, String email) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getUserEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("Not authorized");
        }
        return toResponseDTO(order);
    }

    @Transactional
    public OrderStatusUpdate cancelOrder(Long orderId, String email) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUserEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("Not authorized");
        }
        if (List.of("COOKING", "OUT_FOR_DELIVERY", "DELIVERED").contains(order.getOrderStatus())) {
            throw new RuntimeException("Order cannot be cancelled at this stage");
        }
        order.setOrderStatus("CANCELLED");
        orderRepository.save(order);
        return new OrderStatusUpdate(orderId, "CANCELLED", email);
    }

    // ─── ADMIN ───────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public OrderStatusUpdate updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setOrderStatus(status.toUpperCase());
        orderRepository.save(order);

        try {
            notificationClient.sendNotification(order.getUserEmail(),
                    "Your order #" + id + " status updated to: " + status.toUpperCase(),
                    id);
        } catch (Exception e) {
            log.warn("Notification service unavailable: {}", e.getMessage());
        }

        return new OrderStatusUpdate(id, status.toUpperCase(), order.getUserEmail());
    }

    @Transactional
    public OrderStatusUpdate adminCancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if ("DELIVERED".equals(order.getOrderStatus())) {
            throw new RuntimeException("Delivered order cannot be cancelled");
        }
        order.setOrderStatus("CANCELLED");
        orderRepository.save(order);
        return new OrderStatusUpdate(id, "CANCELLED", order.getUserEmail());
    }

    // ─── Dashboard stats ─────────────────────────────────────────────
    public java.util.Map<String, Object> getDashboardStats() {
        List<Order> orders = orderRepository.findAll();
        long delivered = orders.stream().filter(o -> "DELIVERED".equals(o.getOrderStatus())).count();
        long cancelled = orders.stream().filter(o -> "CANCELLED".equals(o.getOrderStatus())).count();
        long pending   = orders.stream().filter(o -> !"DELIVERED".equals(o.getOrderStatus()) && !"CANCELLED".equals(o.getOrderStatus())).count();
        double revenue = orders.stream().filter(o -> "DELIVERED".equals(o.getOrderStatus()))
                .mapToDouble(o -> o.getTotalAmount() == null ? 0 : o.getTotalAmount()).sum();
        return java.util.Map.of(
                "totalOrders", orders.size(),
                "delivered", delivered,
                "cancelled", cancelled,
                "pending", pending,
                "revenue", revenue
        );
    }

    // ─── Helper ──────────────────────────────────────────────────────
    private OrderResponseDTO toResponseDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream().map(i ->
                new OrderItemDTO(i.getFoodId(), i.getFoodName(), i.getPrice(), i.getQuantity())
        ).collect(Collectors.toList());
        return new OrderResponseDTO(
                order.getId(), order.getOrderStatus(), order.getTotalAmount(),
                order.getCreatedAt(), "CANCELLED".equals(order.getOrderStatus()), itemDTOs
        );
    }
}
