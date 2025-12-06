package com.busapp.backend.service;

import com.google.maps.DistanceMatrixApi;
import com.google.maps.GeoApiContext;
import com.google.maps.model.*;
import com.busapp.backend.config.GoogleMapsConfig;
import org.locationtech.jts.geom.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class GoogleMapsService {

    private static final Logger logger = LoggerFactory.getLogger(GoogleMapsService.class);

    @Autowired(required = false)
    private GeoApiContext geoApiContext;

    @Autowired
    private GoogleMapsConfig googleMapsConfig;

    /**
     * Get travel time with real-time traffic using Distance Matrix API
     * Cached for 5 minutes to reduce API calls
     */
    @Cacheable(value = "distanceMatrix", key = "#originLat + '_' + #originLng + '_' + #destLat + '_' + #destLng", unless = "#result == null")
    public DistanceMatrixResult getDistanceMatrix(double originLat, double originLng,
            double destLat, double destLng) {
        if (!googleMapsConfig.isEnabled() || geoApiContext == null) {
            logger.warn("Google Maps API is not enabled or configured");
            return null;
        }

        try {
            LatLng origin = new LatLng(originLat, originLng);
            LatLng destination = new LatLng(destLat, destLng);

            DistanceMatrix matrix = DistanceMatrixApi.newRequest(geoApiContext)
                    .origins(origin)
                    .destinations(destination)
                    .mode(TravelMode.DRIVING)
                    .departureTime(java.time.Instant.now()) // Current time for real-time traffic
                    .trafficModel(TrafficModel.BEST_GUESS)
                    .await();

            if (matrix.rows.length > 0 && matrix.rows[0].elements.length > 0) {
                DistanceMatrixElement element = matrix.rows[0].elements[0];

                if (element.status == DistanceMatrixElementStatus.OK) {
                    DistanceMatrixResult result = new DistanceMatrixResult();
                    result.setDistanceMeters(element.distance.inMeters);
                    result.setDistanceKm(element.distance.inMeters / 1000.0);
                    result.setDurationSeconds(element.duration.inSeconds);
                    result.setDurationMinutes((int) (element.duration.inSeconds / 60));

                    // Duration in traffic (with real-time traffic data)
                    if (element.durationInTraffic != null) {
                        result.setDurationInTrafficSeconds(element.durationInTraffic.inSeconds);
                        result.setDurationInTrafficMinutes((int) (element.durationInTraffic.inSeconds / 60));
                        result.setHasTrafficData(true);
                    } else {
                        result.setDurationInTrafficSeconds(element.duration.inSeconds);
                        result.setDurationInTrafficMinutes(result.getDurationMinutes());
                        result.setHasTrafficData(false);
                    }

                    return result;
                }
            }

            logger.warn("Google Maps API returned no valid results");
            return null;

        } catch (Exception e) {
            logger.error("Error calling Google Maps Distance Matrix API: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Get travel time between two Points
     */
    public DistanceMatrixResult getDistanceMatrix(Point origin, Point destination) {
        return getDistanceMatrix(origin.getY(), origin.getX(), destination.getY(), destination.getX());
    }

    /**
     * Result object for Distance Matrix API
     */
    public static class DistanceMatrixResult {
        private long distanceMeters;
        private double distanceKm;
        private long durationSeconds;
        private int durationMinutes;
        private long durationInTrafficSeconds;
        private int durationInTrafficMinutes;
        private boolean hasTrafficData;

        // Getters and Setters
        public long getDistanceMeters() {
            return distanceMeters;
        }

        public void setDistanceMeters(long distanceMeters) {
            this.distanceMeters = distanceMeters;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public void setDistanceKm(double distanceKm) {
            this.distanceKm = distanceKm;
        }

        public long getDurationSeconds() {
            return durationSeconds;
        }

        public void setDurationSeconds(long durationSeconds) {
            this.durationSeconds = durationSeconds;
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }

        public void setDurationMinutes(int durationMinutes) {
            this.durationMinutes = durationMinutes;
        }

        public long getDurationInTrafficSeconds() {
            return durationInTrafficSeconds;
        }

        public void setDurationInTrafficSeconds(long durationInTrafficSeconds) {
            this.durationInTrafficSeconds = durationInTrafficSeconds;
        }

        public int getDurationInTrafficMinutes() {
            return durationInTrafficMinutes;
        }

        public void setDurationInTrafficMinutes(int durationInTrafficMinutes) {
            this.durationInTrafficMinutes = durationInTrafficMinutes;
        }

        public boolean isHasTrafficData() {
            return hasTrafficData;
        }

        public void setHasTrafficData(boolean hasTrafficData) {
            this.hasTrafficData = hasTrafficData;
        }
    }
}
