package com.mazen.uberclone.ride_service.service;

import com.mazen.uberclone.dto.Location;
import org.springframework.stereotype.Service;

@Service
public class FareCalculationService {

    private static final double BASE_FARE = 2.50;
    private static final double PER_KM_RATE = 1.50;
    private static final double PER_MINUTE_RATE = 0.25;
    private static final double MINIMUM_FARE = 5.00;

    public Double calculateFare(Location pickup, Location drop) {
        double distance = calculateDistance(
                pickup.getLatitude(), pickup.getLongitude(),
                drop.getLatitude(), drop.getLongitude()
        );

        // Estimate time based on distance (assuming 30 km/h average)
        double estimatedMinutes = (distance / 30.0) * 60;

        double fare = BASE_FARE + (distance * PER_KM_RATE) + (estimatedMinutes * PER_MINUTE_RATE);

        return Math.max(fare, MINIMUM_FARE);
    }

    public Double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Haversine formula
        final int EARTH_RADIUS_KM = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}