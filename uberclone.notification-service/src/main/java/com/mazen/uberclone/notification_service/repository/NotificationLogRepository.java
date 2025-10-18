//package com.mazen.uberclone.notification_service.repository;
//
//import com.mazen.uberclone.notification_service.entity.NotificationLog;
//import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
//import org.springframework.stereotype.Repository;
//import reactor.core.publisher.Flux;
//
//@Repository
//public interface NotificationLogRepository extends ReactiveMongoRepository<NotificationLog, String> {
//    Flux<NotificationLog> findByRecipientId(String recipientId);
//}