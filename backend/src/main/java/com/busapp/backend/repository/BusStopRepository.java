package com.busapp.backend.repository;

import com.busapp.backend.entity.BusStop;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusStopRepository extends JpaRepository<BusStop, Long> {

    Optional<BusStop> findByCode(String code);

    List<BusStop> findByActiveTrue();

    List<BusStop> findByType(String type);

    /**
     * Find bus stops within a radius (in meters) from a point
     * Uses PostGIS ST_DWithin function
     */
    @Query(value = "SELECT * FROM bus_stops bs WHERE ST_DWithin(bs.location, :point, :radiusMeters) AND bs.active = true ORDER BY ST_Distance(bs.location, :point)", nativeQuery = true)
    List<BusStop> findNearbyStops(@Param("point") Point point, @Param("radiusMeters") double radiusMeters);

    /**
     * Search by name (case-insensitive, partial match)
     */
    @Query("SELECT bs FROM BusStop bs WHERE LOWER(bs.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(bs.nameSinhala) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(bs.nameTamil) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<BusStop> searchByName(@Param("searchTerm") String searchTerm);
}
