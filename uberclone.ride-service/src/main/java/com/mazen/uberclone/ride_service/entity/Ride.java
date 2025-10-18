package com.mazen.uberclone.ride_service.entity;

import com.mazen.uberclone.dto.Location;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "rides")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ride {

    @Id
    private String id;

    @Indexed
    private String riderId;

    @Indexed
    private String driverId;

    private Location pickupLocation;
    private Location dropLocation;

    private Double estimatedFare;
    private Double finalFare;
    private Double distanceKm;

    @Indexed
    private RideStatus status;

    @Indexed
    private String idempotencyKey;

    @CreatedDate
    private LocalDateTime requestedAt;

    private LocalDateTime acceptedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public enum RideStatus {
        REQUESTED, ACCEPTED, STARTED, COMPLETED, CANCELLED
    }
}