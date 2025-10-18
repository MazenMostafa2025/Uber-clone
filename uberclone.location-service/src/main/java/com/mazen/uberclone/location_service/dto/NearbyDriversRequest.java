package com.mazen.uberclone.location_service.dto;
import lombok.Data;

@Data
public class NearbyDriversRequest {
    private Double latitude;
    private Double longitude;
    private Double radiusKm = 5.0; // Default 5km radius
}
