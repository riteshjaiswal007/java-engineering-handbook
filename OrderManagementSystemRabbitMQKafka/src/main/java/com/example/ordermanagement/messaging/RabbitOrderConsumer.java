package com.example.ordermanagement.messaging;

import com.example.ordermanagement.service.EventConsumerService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitOrderConsumer {
    private final EventConsumerService consumerService;

    public RabbitOrderConsumer(EventConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @RabbitListener(queues = "${app.messaging.rabbit.queue}")
    public void consume(OrderEvent event) {
        consumerService.process("rabbit-order-consumer", event);
    }
}
