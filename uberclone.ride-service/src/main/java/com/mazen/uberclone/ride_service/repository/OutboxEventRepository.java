package com.mazen.uberclone.ride_service.repository;

import com.mazen.uberclone.ride_service.entity.OutboxEvent;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface OutboxEventRepository extends ReactiveMongoRepository<OutboxEvent, String> {
    Flux<OutboxEvent> findByProcessedFalseOrderByCreatedAtAsc();
}