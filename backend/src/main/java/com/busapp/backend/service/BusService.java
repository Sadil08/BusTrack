package com.busapp.backend.service;

import com.busapp.backend.entity.Bus;
import com.busapp.backend.repository.BusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.busapp.backend.entity.Location;
import java.sql.Timestamp;
import org.locationtech.jts.geom.Point;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@Service
public class BusService {
    @Autowired
    private BusRepository busRepository;



    public List<Bus> getAll() {
        return busRepository.findAll();
    }

    public Bus create(Bus bus) {
        // Logic: e.g., validate driver assignment
        if (bus.getDriver() == null) {
            throw new RuntimeException("Bus must have a driver");
        }
        return busRepository.save(bus);
    }

    public Bus updateLocation(Long id, Point newLocation) {
        Bus bus = busRepository.findById(id).orElseThrow(() -> new RuntimeException("Bus not found"));
        bus.setCurrentLocation(newLocation);
        bus.setLastUpdate(new Timestamp(System.currentTimeMillis()));
        return busRepository.save(bus);
    }

    // More methods, e.g., assignDriver
}