package com.busapp.backend.repository;

import com.busapp.backend.entity.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LostItemRepository extends JpaRepository<LostItem, Long> {
    // Custom: Items for a passenger (via trip)
    List<LostItem> findByTripPassengerId(Long passengerId);

    // Items for a bus (for driver/depot)
    List<LostItem> findByTripBusId(Long busId);
}