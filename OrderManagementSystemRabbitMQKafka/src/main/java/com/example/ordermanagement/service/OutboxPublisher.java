package com.example.ordermanagement.service;

import com.example.ordermanagement.entity.OutboxEvent;
import com.example.ordermanagement.messaging.OrderEvent;
import com.example.ordermanagement.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {
    private final OutboxEventRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.messaging.rabbit.exchange}") private String exchange;
    @Value("${app.messaging.rabbit.routing-key}") private String routingKey;
    @Value("${app.messaging.kafka.topic}") private String kafkaTopic;

    public OutboxPublisher(OutboxEventRepository repository, RabbitTemplate rabbitTemplate,
                           KafkaTemplate<String, OrderEvent> kafkaTemplate, ObjectMapper objectMapper) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${app.messaging.outbox.fixed-delay-ms:1000}")
    public void publishPendingEvents() {
        List<OutboxEvent> pending = repository
                .findTop50ByRabbitPublishedFalseOrKafkaPublishedFalseOrderByCreatedAtAsc();
        for (OutboxEvent row : pending) {
            publishOne(row);
        }
    }

    @Transactional
    public void publishOne(OutboxEvent row) {
        try {
            OrderEvent event = objectMapper.readValue(row.getPayload(), OrderEvent.class);
            if (!row.isRabbitPublished()) {
                CorrelationData correlation = new CorrelationData(row.getId().toString());
                rabbitTemplate.convertAndSend(exchange, routingKey, event, correlation);
                CorrelationData.Confirm confirm = correlation.getFuture().get(10, TimeUnit.SECONDS);
                if (!confirm.isAck()) throw new IllegalStateException("RabbitMQ NACK: " + confirm.getReason());
                row.setRabbitPublished(true);
                repository.save(row);
            }
            if (!row.isKafkaPublished()) {
                kafkaTemplate.send(kafkaTopic, event.orderNumber(), event).get(10, TimeUnit.SECONDS);
                row.setKafkaPublished(true);
                repository.save(row);
            }
            row.setLastError(null);
        } catch (Exception ex) {
            row.setLastError(ex.getClass().getSimpleName() + ": " + ex.getMessage());
            repository.save(row);
        }
    }
}
