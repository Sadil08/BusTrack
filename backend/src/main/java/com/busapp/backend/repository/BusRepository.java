package com.busapp.backend.repository;

import com.busapp.backend.entity.Bus;
import com.busapp.backend.entity.BusStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {
    // Custom query example: find buses on a route
    List<Bus> findByRouteId(Long routeId);

    List<Bus> findByRouteIdAndStatus(Long routeId, BusStatus status);
}