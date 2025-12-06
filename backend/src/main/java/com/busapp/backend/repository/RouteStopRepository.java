package com.busapp.backend.repository;

import com.busapp.backend.entity.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteStopRepository extends JpaRepository<RouteStop, Long> {

    List<RouteStop> findByRouteIdOrderBySequenceOrderAsc(Long routeId);

    List<RouteStop> findByBusStopId(Long busStopId);

    @Query("SELECT rs FROM RouteStop rs WHERE rs.route.id = :routeId AND rs.busStop.id = :busStopId")
    RouteStop findByRouteIdAndBusStopId(@Param("routeId") Long routeId, @Param("busStopId") Long busStopId);

    @Query("SELECT rs FROM RouteStop rs WHERE rs.route.id = :routeId AND rs.isMajorStop = true ORDER BY rs.sequenceOrder ASC")
    List<RouteStop> findMajorStopsByRoute(@Param("routeId") Long routeId);
}
