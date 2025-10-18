package com.mazen.uberclone.notification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideNotificationDto {
    private String rideId;
    private String riderId;
    private String driverId;
    private String type; // RIDE_REQUEST, RIDE_ACCEPTED, RIDE_STARTED, RIDE_COMPLETED, RIDE_CANCELLED
    private String message;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String pickupAddress;
    private Double dropLatitude;
    private Double dropLongitude;
    private String dropAddress;
    private Double estimatedFare;
    private Double distanceKm;
    private Long timestamp;
}