package com.example.ordermanagement.messaging;

import com.example.ordermanagement.service.EventConsumerService;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
public class KafkaOrderConsumer {
    private final EventConsumerService consumerService;

    public KafkaOrderConsumer(EventConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0),
            dltTopicSuffix = "-dlt")
    @KafkaListener(topics = "${app.messaging.kafka.topic}", groupId = "order-management-consumer")
    public void consume(OrderEvent event) {
        consumerService.process("kafka-order-consumer", event);
    }

    @DltHandler
    public void handleDlt(OrderEvent event) {
        // Persist/alert on DLT in a production implementation.
        System.err.println("Kafka DLT received event: " + event.eventId());
    }
}
