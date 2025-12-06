package com.busapp.backend.controller;

import com.busapp.backend.service.ETAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/eta")
public class ETAController {

    @Autowired
    private ETAService etaService;

    /**
     * Get ETA for a specific bus to a specific stop
     * GET /eta/bus/{busId}/stop/{stopId}
     */
    @GetMapping("/bus/{busId}/stop/{stopId}")
    public ResponseEntity<ETAService.ETAResult> getBusETA(
            @PathVariable Long busId,
            @PathVariable Long stopId) {

        ETAService.ETAResult result = etaService.estimateArrivalTime(busId, stopId);
        return ResponseEntity.ok(result);
    }

    /**
     * Get ETAs for all buses on a route to a specific stop
     * GET /eta/route/{routeId}/stop/{stopId}
     */
    @GetMapping("/route/{routeId}/stop/{stopId}")
    public ResponseEntity<List<ETAService.ETAResult>> getRouteETAs(
            @PathVariable Long routeId,
            @PathVariable Long stopId) {

        List<ETAService.ETAResult> results = etaService.getETAsForStop(routeId, stopId);
        return ResponseEntity.ok(results);
    }

    /**
     * Estimate trip duration between two stops on a route
     * GET /eta/route/{routeId}/duration?from={fromStopId}&to={toStopId}
     */
    @GetMapping("/route/{routeId}/duration")
    public ResponseEntity<ETAService.TripDurationResult> getTripDuration(
            @PathVariable Long routeId,
            @RequestParam Long from,
            @RequestParam Long to) {

        ETAService.TripDurationResult result = etaService.estimateTripDuration(routeId, from, to);
        return ResponseEntity.ok(result);
    }

    /**
     * Calculate distance between two GPS coordinates
     * GET /eta/distance?lat1={lat1}&lon1={lon1}&lat2={lat2}&lon2={lon2}
     */
    @GetMapping("/distance")
    public ResponseEntity<Map<String, Object>> calculateDistance(
            @RequestParam double lat1,
            @RequestParam double lon1,
            @RequestParam double lat2,
            @RequestParam double lon2) {

        org.locationtech.jts.geom.GeometryFactory gf = new org.locationtech.jts.geom.GeometryFactory(
                new org.locationtech.jts.geom.PrecisionModel(), 4326);
        org.locationtech.jts.geom.Point point1 = gf.createPoint(new org.locationtech.jts.geom.Coordinate(lon1, lat1));
        org.locationtech.jts.geom.Point point2 = gf.createPoint(new org.locationtech.jts.geom.Coordinate(lon2, lat2));

        double distanceKm = etaService.calculateDistance(point1, point2);

        Map<String, Object> response = new HashMap<>();
        response.put("distanceKm", distanceKm);
        response.put("distanceMeters", distanceKm * 1000);

        return ResponseEntity.ok(response);
    }
}
