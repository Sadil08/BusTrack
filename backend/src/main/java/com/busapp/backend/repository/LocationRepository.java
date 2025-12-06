package com.busapp.backend.repository;

import com.busapp.backend.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {
    // Custom query: Get recent locations for a bus
    @Query("SELECT l FROM Location l WHERE l.bus.id = :busId ORDER BY l.timestamp DESC")
    List<Location> findRecentByBusId(Long busId);
}