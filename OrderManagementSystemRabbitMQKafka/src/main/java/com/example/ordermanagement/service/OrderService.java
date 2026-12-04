package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.OrderRequest;
import com.example.ordermanagement.entity.*;
import com.example.ordermanagement.exception.ResourceNotFoundException;
import com.example.ordermanagement.messaging.OrderEvent;
import com.example.ordermanagement.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OutboxEventRepository outboxRepository,
                        ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public Order create(OrderRequest request) {
        if (orderRepository.existsByOrderNumber(request.getOrderNumber())) {
            throw new IllegalArgumentException("Order number already exists: " + request.getOrderNumber());
        }
        Order order = new Order();
        apply(order, request);
        Order saved = orderRepository.save(order);
        addOutboxEvent(saved, "ORDER_CREATED");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() { return orderRepository.findAll(); }

    @Transactional(readOnly = true)
    public Order findById(Long id) { return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id)); }

    @Transactional(readOnly = true)
    public List<Order> findByStatus(OrderStatus status) { return orderRepository.findByStatus(status); }

    public Order update(Long id, OrderRequest request) {
        Order order = findById(id);
        orderRepository.findByOrderNumber(request.getOrderNumber()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw new IllegalArgumentException("Order number already exists");
        });
        apply(order, request);
        Order saved = orderRepository.save(order);
        addOutboxEvent(saved, "ORDER_UPDATED");
        return saved;
    }

    public Order cancel(Long id) {
        Order order = findById(id);
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        addOutboxEvent(saved, "ORDER_CANCELLED");
        return saved;
    }

    public void delete(Long id) {
        Order order = findById(id);
        orderRepository.delete(order);
        addOutboxEvent(order, "ORDER_DELETED");
    }

    private void apply(Order order, OrderRequest request) {
        order.setOrderNumber(request.getOrderNumber());
        order.setCustomerName(request.getCustomerName());
        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(request.getUnitPrice());
        if (request.getStatus() != null) order.setStatus(request.getStatus());
        else if (order.getStatus() == null) order.setStatus(OrderStatus.CREATED);
    }

    private void addOutboxEvent(Order order, String eventType) {
        try {
            OrderEvent event = OrderEvent.from(order, eventType);
            outboxRepository.save(new OutboxEvent(event.eventId(), eventType, objectMapper.writeValueAsString(event)));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize order event", ex);
        }
    }
}
