package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.OrderRequest;
import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.exception.ResourceNotFoundException;
import com.example.ordermanagement.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(OrderRequest request) {
        if (orderRepository.existsByOrderNumber(request.getOrderNumber())) {
            throw new IllegalArgumentException("Order number already exists: " + request.getOrderNumber());
        }
        Order order = new Order();
        copyRequestToEntity(request, order);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    public Order updateOrder(Long id, OrderRequest request) {
        Order order = getOrderById(id);
        orderRepository.findByOrderNumber(request.getOrderNumber()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Order number already exists: " + request.getOrderNumber());
            }
        });
        copyRequestToEntity(request, order);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }

    private void copyRequestToEntity(OrderRequest request, Order order) {
        order.setOrderNumber(request.getOrderNumber());
        order.setCustomerName(request.getCustomerName());
        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(request.getUnitPrice());
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            order.setStatus(request.getStatus().toUpperCase());
        } else if (order.getStatus() == null) {
            order.setStatus("CREATED");
        }
    }
}
