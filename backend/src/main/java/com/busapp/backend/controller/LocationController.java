package com.busapp.backend.controller;

import com.busapp.backend.entity.Location;
import com.busapp.backend.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/locations")
public class LocationController {
    @Autowired
    private LocationService locationService;

    @GetMapping
    public List<Location> getAll() {
        return locationService.getAll();
    }

    @PostMapping
    public Location create(@RequestBody Location location) {
        return locationService.create(location);
    }

    @GetMapping("/bus/{busId}/recent")
    public List<Location> getRecentForBus(@PathVariable Long busId) {
        return locationService.getRecentForBus(busId);
    }
}