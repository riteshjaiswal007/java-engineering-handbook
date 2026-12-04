package com.example.ordermanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox_events", indexes = @Index(name = "idx_outbox_pending", columnList = "rabbit_published,kafka_published"))
public class OutboxEvent {
    @Id
    private UUID id;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Lob
    @Column(nullable = false)
    private String payload;

    @Column(name = "rabbit_published", nullable = false)
    private boolean rabbitPublished;

    @Column(name = "kafka_published", nullable = false)
    private boolean kafkaPublished;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    protected OutboxEvent() {}

    public OutboxEvent(UUID id, String eventType, String payload) {
        this.id = id;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
    public boolean isRabbitPublished() { return rabbitPublished; }
    public void setRabbitPublished(boolean value) { rabbitPublished = value; }
    public boolean isKafkaPublished() { return kafkaPublished; }
    public void setKafkaPublished(boolean value) { kafkaPublished = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
}
