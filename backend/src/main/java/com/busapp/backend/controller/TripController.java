package com.busapp.backend.controller;

import com.busapp.backend.entity.Trip;
import com.busapp.backend.service.TripService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/trips")
public class TripController {
    @Autowired
    private TripService tripService;

    @GetMapping
    public List<Trip> getAll() {
        return tripService.getAll();
    }

    @PostMapping
    public Trip startTrip(@RequestBody Trip trip) {
        return tripService.startTrip(trip);
    }

    @PutMapping("/{id}/confirm")
    public Trip confirmTrip(@PathVariable Long id) {
        return tripService.confirmTrip(id);
    }

    @PutMapping("/{id}/end")
    public Trip endTrip(@PathVariable Long id) {
        return tripService.endTrip(id);
    }

    @GetMapping("/passenger/{passengerId}")
    public List<Trip> getForPassenger(@PathVariable Long passengerId) {
        return tripService.getForPassenger(passengerId);
    }

    @GetMapping("/passenger/{passengerId}/ongoing")
    public List<Trip> getOngoingForPassenger(@PathVariable Long passengerId) {
        return tripService.getOngoingForPassenger(passengerId);
    }
}