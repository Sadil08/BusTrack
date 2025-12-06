package com.busapp.backend.repository;

import com.busapp.backend.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    // Custom: Get trips for a passenger
    List<Trip> findByPassengerId(Long passengerId);

    // Recent unended trip
    @Query("SELECT t FROM Trip t WHERE t.passenger.id = :passengerId AND t.endTime IS NULL ORDER BY t.startTime DESC")
    List<Trip> findOngoingByPassengerId(Long passengerId);
}