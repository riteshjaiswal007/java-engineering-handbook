package com.example.ordermanagement.service;

import com.example.ordermanagement.entity.ProcessedEvent;
import com.example.ordermanagement.messaging.OrderEvent;
import com.example.ordermanagement.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventConsumerService {
    private static final Logger log = LoggerFactory.getLogger(EventConsumerService.class);
    private final ProcessedEventRepository repository;

    public EventConsumerService(ProcessedEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void process(String consumerName, OrderEvent event) {
        String eventId = event.eventId().toString();
        if (repository.existsByConsumerNameAndEventId(consumerName, eventId)) {
            log.info("Duplicate event ignored. consumer={}, eventId={}", consumerName, eventId);
            return;
        }
        // Replace this log with the real downstream business operation.
        log.info("Processed event. consumer={}, type={}, orderNumber={}, status={}",
                consumerName, event.eventType(), event.orderNumber(), event.status());
        repository.save(new ProcessedEvent(consumerName, eventId));
    }
}
