package com.mazen.uberclone.ride_service.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "outbox_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent {

    @Id
    private String id;

    private String aggregateId;
    private String eventType;
    private String payload;

    @Indexed
    private Boolean processed = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime processedAt;
}