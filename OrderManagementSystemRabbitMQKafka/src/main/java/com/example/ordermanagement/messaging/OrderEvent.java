package com.example.ordermanagement.messaging;

import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderEvent(
        UUID eventId,
        String eventType,
        Long orderId,
        String orderNumber,
        String customerName,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        OrderStatus status,
        LocalDateTime occurredAt) {

    public static OrderEvent from(Order order, String eventType) {
        return new OrderEvent(UUID.randomUUID(), eventType, order.getId(), order.getOrderNumber(),
                order.getCustomerName(), order.getProductName(), order.getQuantity(),
                order.getUnitPrice(), order.getStatus(), LocalDateTime.now());
    }
}
