package com.example.ordermanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "processed_events",
       uniqueConstraints = @UniqueConstraint(name = "uk_consumer_event", columnNames = {"consumer_name", "event_id"}))
public class ProcessedEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "consumer_name", nullable = false, length = 40)
    private String consumerName;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt = LocalDateTime.now();

    protected ProcessedEvent() {}

    public ProcessedEvent(String consumerName, String eventId) {
        this.consumerName = consumerName;
        this.eventId = eventId;
    }
}
