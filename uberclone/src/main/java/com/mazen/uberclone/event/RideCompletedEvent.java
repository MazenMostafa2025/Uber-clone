package com.mazen.uberclone.event;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideCompletedEvent {
    private String rideId;
    private Double finalFare;
    private LocalDateTime completedAt;
}