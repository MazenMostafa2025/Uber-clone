package com.mazen.uberclone.event;

import com.mazen.uberclone.dto.Location;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestedEvent {
    private String rideId;
    private String userId;
    private Location pickupLocation;
    private Location dropLocation;
    private Double estimatedFare;
    private Double distanceKm;
    private LocalDateTime requestedAt;
    private String idempotencyKey;
}