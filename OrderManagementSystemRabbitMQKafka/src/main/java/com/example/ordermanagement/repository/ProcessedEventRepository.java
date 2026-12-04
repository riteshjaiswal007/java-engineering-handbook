package com.example.ordermanagement.repository;

import com.example.ordermanagement.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {
    boolean existsByConsumerNameAndEventId(String consumerName, String eventId);
}
