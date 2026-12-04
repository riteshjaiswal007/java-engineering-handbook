package com.example.ordermanagement.dto;

import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id, String orderNumber, String customerName, String productName,
        Integer quantity, BigDecimal unitPrice, OrderStatus status,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getCustomerName(),
                order.getProductName(), order.getQuantity(), order.getUnitPrice(),
                order.getStatus(), order.getCreatedAt(), order.getUpdatedAt());
    }
}
