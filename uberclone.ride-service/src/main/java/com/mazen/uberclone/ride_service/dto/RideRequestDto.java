package com.mazen.uberclone.ride_service.dto;

import com.mazen.uberclone.dto.Location;
import lombok.Data;

@Data
public class RideRequestDto {
    private Location pickupLocation;
    private Location dropLocation;
    private String idempotencyKey;
}