package com.busapp.backend.service;

import com.busapp.backend.entity.Location;
import com.busapp.backend.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import java.sql.Timestamp;
import java.util.List;

@Service
public class LocationService {
    @Autowired
    private LocationRepository locationRepository;

    public List<Location> getAll() {
        return locationRepository.findAll();
    }

    public Location create(Location location) {
        location.setTimestamp(new Timestamp(System.currentTimeMillis()));
        return locationRepository.save(location);
    }

    public List<Location> getRecentForBus(Long busId) {
        return locationRepository.findRecentByBusId(busId);
    }
}