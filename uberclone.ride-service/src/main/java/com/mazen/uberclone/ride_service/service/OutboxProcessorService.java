package com.mazen.uberclone.ride_service.service;

import com.mazen.uberclone.ride_service.entity.OutboxEvent;
import com.mazen.uberclone.ride_service.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxProcessorService {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 5000) // Process every 5 seconds
    public void processOutboxEvents() {
        outboxRepository.findByProcessedFalseOrderByCreatedAtAsc()
                .flatMap(this::publishEvent)
                .subscribe();
    }

    private Flux<OutboxEvent> publishEvent(OutboxEvent event) {
        try {
            String topic = determineTopicFromEventType(event.getEventType());
            kafkaTemplate.send(topic, event.getAggregateId(), event.getPayload());

            event.setProcessed(true);
            event.setProcessedAt(LocalDateTime.now());

            log.info("Published event {} to topic {}", event.getEventType(), topic);

            return Flux.just(event).flatMap(outboxRepository::save);
        } catch (Exception e) {
            log.error("Failed to publish event: {}", e.getMessage());
            return Flux.empty();
        }
    }

    private String determineTopicFromEventType(String eventType) {
        return switch (eventType) {
            case "RideRequestedEvent" -> "ride-requested";
            case "RideAcceptedEvent" -> "ride-accepted";
            case "RideCompletedEvent" -> "ride-completed";
            default -> "ride-events";
        };
    }
}