package com.busapp.backend.service;

import com.busapp.backend.entity.BusStop;
import com.busapp.backend.repository.BusStopRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BusStopService {

    @Autowired
    private BusStopRepository busStopRepository;

    private static final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    /**
     * Get all active bus stops
     */
    public List<BusStop> getAllActiveStops() {
        return busStopRepository.findByActiveTrue();
    }

    /**
     * Get bus stop by ID
     */
    public BusStop getStopById(Long id) {
        return busStopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus stop not found"));
    }

    /**
     * Get bus stop by code
     */
    public BusStop getStopByCode(String code) {
        return busStopRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Bus stop not found"));
    }

    /**
     * Find nearby bus stops within radius
     */
    public List<BusStop> findNearbyStops(double latitude, double longitude, double radiusKm) {
        Point point = geometryFactory.createPoint(new Coordinate(longitude, latitude));
        double radiusMeters = radiusKm * 1000; // Convert km to meters
        return busStopRepository.findNearbyStops(point, radiusMeters);
    }

    /**
     * Search bus stops by name
     */
    public List<BusStop> searchByName(String searchTerm) {
        return busStopRepository.searchByName(searchTerm);
    }

    /**
     * Create new bus stop
     */
    public BusStop createStop(BusStop busStop) {
        return busStopRepository.save(busStop);
    }

    /**
     * Update bus stop
     */
    public BusStop updateStop(Long id, BusStop updatedStop) {
        BusStop existing = getStopById(id);
        existing.setName(updatedStop.getName());
        existing.setNameSinhala(updatedStop.getNameSinhala());
        existing.setNameTamil(updatedStop.getNameTamil());
        existing.setLocation(updatedStop.getLocation());
        existing.setType(updatedStop.getType());
        existing.setAmenities(updatedStop.getAmenities());
        existing.setActive(updatedStop.getActive());
        return busStopRepository.save(existing);
    }

    /**
     * Delete/deactivate bus stop
     */
    public void deactivateStop(Long id) {
        BusStop stop = getStopById(id);
        stop.setActive(false);
        busStopRepository.save(stop);
    }

    /**
     * Create a Point from latitude and longitude
     */
    public Point createPoint(double latitude, double longitude) {
        return geometryFactory.createPoint(new Coordinate(longitude, latitude));
    }
}
