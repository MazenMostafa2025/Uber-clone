package com.mazen.uberclone.location_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverLocation {
    private String driverId;
    private Double latitude;
    private Double longitude;
    private Boolean isAvailable;
    private LocalDateTime lastUpdated;
}