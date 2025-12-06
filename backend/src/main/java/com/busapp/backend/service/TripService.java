package com.busapp.backend.service;

import com.busapp.backend.entity.Trip;
import com.busapp.backend.repository.TripRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import java.sql.Timestamp;
import java.util.List;

@Service
public class TripService {
    @Autowired
    private TripRepository tripRepository;

    public List<Trip> getAll() {
        return tripRepository.findAll();
    }

    public Trip startTrip(Trip trip) {
        trip.setStartTime(new Timestamp(System.currentTimeMillis()));
        trip.setConfirmed(false);  // Confirm later
        return tripRepository.save(trip);
    }

    public Trip confirmTrip(Long id) {
        Trip trip = tripRepository.findById(id).orElseThrow(() -> new RuntimeException("Trip not found"));
        trip.setConfirmed(true);
        return tripRepository.save(trip);
    }

    public Trip endTrip(Long id) {
        Trip trip = tripRepository.findById(id).orElseThrow(() -> new RuntimeException("Trip not found"));
        trip.setEndTime(new Timestamp(System.currentTimeMillis()));
        return tripRepository.save(trip);
    }

    public List<Trip> getForPassenger(Long passengerId) {
        return tripRepository.findByPassengerId(passengerId);
    }

    public List<Trip> getOngoingForPassenger(Long passengerId) {
        return tripRepository.findOngoingByPassengerId(passengerId);
    }
}