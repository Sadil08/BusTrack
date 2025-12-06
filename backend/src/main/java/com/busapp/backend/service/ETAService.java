package com.busapp.backend.service;

import com.busapp.backend.entity.*;
import com.busapp.backend.repository.*;
import com.busapp.backend.service.GoogleMapsService.DistanceMatrixResult;
import org.locationtech.jts.geom.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.sql.Timestamp;
import java.time.LocalTime;
import java.util.List;

@Service
public class ETAService {

    private static final Logger logger = LoggerFactory.getLogger(ETAService.class);

    @Autowired
    private RouteStopRepository routeStopRepository;

    @Autowired
    private BusRepository busRepository;

    @Autowired(required = false)
    private GoogleMapsService googleMapsService;

    private static final double DEFAULT_SPEED_KMH = 30.0; // Default bus speed in km/h
    private static final double EARTH_RADIUS_KM = 6371.0; // Earth radius for distance calculations

    /**
     * Calculate ETA for a bus to reach a specific stop
     * Uses Google Maps API if available, falls back to basic algorithm
     */
    public ETAResult estimateArrivalTime(Long busId, Long targetStopId) {
        // Get bus current location
        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        Point currentLocation = bus.getCurrentLocation();
        if (currentLocation == null) {
            throw new RuntimeException("Bus location not available");
        }

        // Get target stop
        RouteStop targetRouteStop = routeStopRepository.findById(targetStopId)
                .orElseThrow(() -> new RuntimeException("Stop not found"));

        BusStop targetStop = targetRouteStop.getBusStop();

        // Try Google Maps API first for real-time traffic
        DistanceMatrixResult googleResult = null;
        if (googleMapsService != null) {
            try {
                googleResult = googleMapsService.getDistanceMatrix(currentLocation, targetStop.getLocation());
            } catch (Exception e) {
                logger.warn("Google Maps API failed, falling back to basic algorithm: " + e.getMessage());
            }
        }

        double distanceKm;
        int timeMinutes;
        String method;

        if (googleResult != null && googleResult.isHasTrafficData()) {
            // Use Google Maps data with traffic
            distanceKm = googleResult.getDistanceKm();
            timeMinutes = googleResult.getDurationInTrafficMinutes();
            method = "GOOGLE_MAPS_TRAFFIC";
            logger.info("Using Google Maps with traffic data for ETA calculation");
        } else if (googleResult != null) {
            // Use Google Maps data without traffic
            distanceKm = googleResult.getDistanceKm();
            timeMinutes = googleResult.getDurationMinutes();
            method = "GOOGLE_MAPS";
            logger.info("Using Google Maps without traffic data for ETA calculation");
        } else {
            // Fallback to basic Haversine + time-of-day algorithm
            distanceKm = calculateDistance(currentLocation, targetStop.getLocation());
            double averageSpeed = getAverageSpeed(bus.getRoute(), LocalTime.now());
            double timeHours = distanceKm / averageSpeed;
            timeMinutes = (int) Math.ceil(timeHours * 60);
            method = "BASIC_HAVERSINE";
            logger.info("Using basic Haversine algorithm for ETA calculation");
        }

        // Calculate ETA timestamp
        Timestamp eta = new Timestamp(System.currentTimeMillis() + (timeMinutes * 60 * 1000L));

        ETAResult result = new ETAResult();
        result.setBusId(busId);
        result.setBusNumberPlate(bus.getNumberPlate());
        result.setTargetStopId(targetStop.getId());
        result.setTargetStopName(targetStop.getName());
        result.setDistanceKm(distanceKm);
        result.setEstimatedMinutes(timeMinutes);
        result.setEstimatedArrival(eta);
        result.setConfidence(calculateConfidence(distanceKm, googleResult != null));
        result.setCalculationMethod(method);

        return result;
    }

    /**
     * Estimate trip duration between two stops
     */
    public TripDurationResult estimateTripDuration(Long routeId, Long fromStopId, Long toStopId) {
        // Find route stops
        RouteStop fromRouteStop = routeStopRepository.findByRouteIdAndBusStopId(routeId, fromStopId);
        RouteStop toRouteStop = routeStopRepository.findByRouteIdAndBusStopId(routeId, toStopId);

        if (fromRouteStop == null || toRouteStop == null) {
            throw new RuntimeException("Stops not found on this route");
        }

        // Check sequence order
        if (fromRouteStop.getSequenceOrder() >= toRouteStop.getSequenceOrder()) {
            throw new RuntimeException("Invalid stop sequence");
        }

        // Calculate distance and time between stops
        double distanceKm = 0.0;
        int estimatedMinutes = 0;

        // If distance is pre-calculated in RouteStop
        if (fromRouteStop.getDistanceFromStart() != null && toRouteStop.getDistanceFromStart() != null) {
            distanceKm = toRouteStop.getDistanceFromStart() - fromRouteStop.getDistanceFromStart();
        }

        if (fromRouteStop.getEstimatedTimeFromStart() != null && toRouteStop.getEstimatedTimeFromStart() != null) {
            estimatedMinutes = toRouteStop.getEstimatedTimeFromStart() - fromRouteStop.getEstimatedTimeFromStart();
        } else {
            // Calculate based on distance and average speed
            double averageSpeed = getAverageSpeed(fromRouteStop.getRoute(), LocalTime.now());
            estimatedMinutes = (int) Math.ceil((distanceKm / averageSpeed) * 60);
        }

        TripDurationResult result = new TripDurationResult();
        result.setRouteId(routeId);
        result.setFromStopId(fromStopId);
        result.setFromStopName(fromRouteStop.getBusStop().getName());
        result.setToStopId(toStopId);
        result.setToStopName(toRouteStop.getBusStop().getName());
        result.setDistanceKm(distanceKm);
        result.setEstimatedMinutes(estimatedMinutes);

        return result;
    }

    /**
     * Get average bus speed for a route at specific time
     * Uses historical data if available, otherwise returns default
     */
    public double getAverageSpeed(Route route, LocalTime timeOfDay) {
        // TODO: Implement historical data analysis
        // For now, return default speed with time-of-day adjustments

        int hour = timeOfDay.getHour();

        // Peak hours (slower): 7-9 AM, 5-7 PM
        if ((hour >= 7 && hour <= 9) || (hour >= 17 && hour <= 19)) {
            return DEFAULT_SPEED_KMH * 0.7; // 30% slower during peak hours
        }

        // Night hours (faster): 10 PM - 5 AM
        if (hour >= 22 || hour <= 5) {
            return DEFAULT_SPEED_KMH * 1.2; // 20% faster at night
        }

        return DEFAULT_SPEED_KMH;
    }

    /**
     * Calculate distance between two points using Haversine formula
     * Returns distance in kilometers
     */
    public double calculateDistance(Point point1, Point point2) {
        double lat1 = point1.getY();
        double lon1 = point1.getX();
        double lat2 = point2.getY();
        double lon2 = point2.getX();

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Calculate confidence level for ETA
     * Based on distance and whether we have Google Maps data
     */
    private String calculateConfidence(double distanceKm, boolean hasGoogleMapsData) {
        if (hasGoogleMapsData) {
            // Google Maps data = higher confidence
            if (distanceKm < 10.0) {
                return "VERY_HIGH";
            } else if (distanceKm < 30.0) {
                return "HIGH";
            } else {
                return "MEDIUM";
            }
        } else {
            // Basic algorithm = lower confidence
            if (distanceKm < 5.0) {
                return "HIGH";
            } else if (distanceKm < 15.0) {
                return "MEDIUM";
            } else {
                return "LOW";
            }
        }
    }

    /**
     * Get ETA for all buses on a route to a specific stop
     */
    public List<ETAResult> getETAsForStop(Long routeId, Long stopId) {
        // Get all active buses on this route
        List<Bus> buses = busRepository.findByRouteIdAndStatus(routeId, BusStatus.ACTIVE);

        return buses.stream()
                .filter(bus -> bus.getCurrentLocation() != null)
                .map(bus -> {
                    try {
                        return estimateArrivalTime(bus.getId(), stopId);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(eta -> eta != null)
                .sorted((a, b) -> a.getEstimatedMinutes().compareTo(b.getEstimatedMinutes()))
                .toList();
    }

    /**
     * Inner class for ETA results
     */
    public static class ETAResult {
        private Long busId;
        private String busNumberPlate;
        private Long targetStopId;
        private String targetStopName;
        private Double distanceKm;
        private Integer estimatedMinutes;
        private Timestamp estimatedArrival;
        private String confidence;
        private String calculationMethod; // GOOGLE_MAPS_TRAFFIC, GOOGLE_MAPS, BASIC_HAVERSINE

        // Getters and Setters
        public Long getBusId() {
            return busId;
        }

        public void setBusId(Long busId) {
            this.busId = busId;
        }

        public String getBusNumberPlate() {
            return busNumberPlate;
        }

        public void setBusNumberPlate(String busNumberPlate) {
            this.busNumberPlate = busNumberPlate;
        }

        public Long getTargetStopId() {
            return targetStopId;
        }

        public void setTargetStopId(Long targetStopId) {
            this.targetStopId = targetStopId;
        }

        public String getTargetStopName() {
            return targetStopName;
        }

        public void setTargetStopName(String targetStopName) {
            this.targetStopName = targetStopName;
        }

        public Double getDistanceKm() {
            return distanceKm;
        }

        public void setDistanceKm(Double distanceKm) {
            this.distanceKm = distanceKm;
        }

        public Integer getEstimatedMinutes() {
            return estimatedMinutes;
        }

        public void setEstimatedMinutes(Integer estimatedMinutes) {
            this.estimatedMinutes = estimatedMinutes;
        }

        public Timestamp getEstimatedArrival() {
            return estimatedArrival;
        }

        public void setEstimatedArrival(Timestamp estimatedArrival) {
            this.estimatedArrival = estimatedArrival;
        }

        public String getConfidence() {
            return confidence;
        }

        public void setConfidence(String confidence) {
            this.confidence = confidence;
        }

        public String getCalculationMethod() {
            return calculationMethod;
        }

        public void setCalculationMethod(String calculationMethod) {
            this.calculationMethod = calculationMethod;
        }
    }

    /**
     * Inner class for trip duration results
     */
    public static class TripDurationResult {
        private Long routeId;
        private Long fromStopId;
        private String fromStopName;
        private Long toStopId;
        private String toStopName;
        private Double distanceKm;
        private Integer estimatedMinutes;

        // Getters and Setters
        public Long getRouteId() {
            return routeId;
        }

        public void setRouteId(Long routeId) {
            this.routeId = routeId;
        }

        public Long getFromStopId() {
            return fromStopId;
        }

        public void setFromStopId(Long fromStopId) {
            this.fromStopId = fromStopId;
        }

        public String getFromStopName() {
            return fromStopName;
        }

        public void setFromStopName(String fromStopName) {
            this.fromStopName = fromStopName;
        }

        public Long getToStopId() {
            return toStopId;
        }

        public void setToStopId(Long toStopId) {
            this.toStopId = toStopId;
        }

        public String getToStopName() {
            return toStopName;
        }

        public void setToStopName(String toStopName) {
            this.toStopName = toStopName;
        }

        public Double getDistanceKm() {
            return distanceKm;
        }

        public void setDistanceKm(Double distanceKm) {
            this.distanceKm = distanceKm;
        }

        public Integer getEstimatedMinutes() {
            return estimatedMinutes;
        }

        public void setEstimatedMinutes(Integer estimatedMinutes) {
            this.estimatedMinutes = estimatedMinutes;
        }
    }
}
