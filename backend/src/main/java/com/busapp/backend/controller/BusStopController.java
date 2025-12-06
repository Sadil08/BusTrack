package com.busapp.backend.controller;

import com.busapp.backend.entity.BusStop;
import com.busapp.backend.service.BusStopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/bus-stops")
public class BusStopController {

    @Autowired
    private BusStopService busStopService;

    /**
     * Get all active bus stops
     */
    @GetMapping
    public ResponseEntity<List<BusStop>> getAllStops() {
        return ResponseEntity.ok(busStopService.getAllActiveStops());
    }

    /**
     * Get bus stop by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<BusStop> getStopById(@PathVariable Long id) {
        return ResponseEntity.ok(busStopService.getStopById(id));
    }

    /**
     * Find nearby bus stops
     * GET /bus-stops/nearby?lat=6.9344&lng=79.8478&radius=1.0
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<BusStop>> findNearbyStops(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "1.0") double radius) {
        return ResponseEntity.ok(busStopService.findNearbyStops(lat, lng, radius));
    }

    /**
     * Search bus stops by name
     * GET /bus-stops/search?q=Fort
     */
    @GetMapping("/search")
    public ResponseEntity<List<BusStop>> searchStops(@RequestParam String q) {
        return ResponseEntity.ok(busStopService.searchByName(q));
    }

    /**
     * Create new bus stop (admin only)
     */
    @PostMapping
    public ResponseEntity<BusStop> createStop(@RequestBody BusStop busStop) {
        return ResponseEntity.ok(busStopService.createStop(busStop));
    }

    /**
     * Update bus stop (admin only)
     */
    @PutMapping("/{id}")
    public ResponseEntity<BusStop> updateStop(@PathVariable Long id, @RequestBody BusStop busStop) {
        return ResponseEntity.ok(busStopService.updateStop(id, busStop));
    }

    /**
     * Deactivate bus stop (admin only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateStop(@PathVariable Long id) {
        busStopService.deactivateStop(id);
        return ResponseEntity.ok().build();
    }
}
