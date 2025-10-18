package com.mazen.uberclone.ride_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private static final String IDEMPOTENCY_PREFIX = "idempotency:";
    private static final Duration EXPIRATION = Duration.ofHours(24);

    public Mono<Boolean> isRequestProcessed(String idempotencyKey) {
        return redisTemplate.hasKey(IDEMPOTENCY_PREFIX + idempotencyKey);
    }

    public Mono<Boolean> markRequestAsProcessed(String idempotencyKey, String result) {
        return redisTemplate.opsForValue()
                .set(IDEMPOTENCY_PREFIX + idempotencyKey, result, EXPIRATION);
    }

    public Mono<String> getProcessedResult(String idempotencyKey) {
        return redisTemplate.opsForValue()
                .get(IDEMPOTENCY_PREFIX + idempotencyKey);
    }
}