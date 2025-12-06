package com.busapp.backend.service;

import com.busapp.backend.entity.LostItem;
import com.busapp.backend.repository.LostItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.busapp.backend.entity.LostItem.ItemStatus;
import com.busapp.backend.service.NotificationService;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@Service
public class LostItemService {
    @Autowired
    private LostItemRepository lostItemRepository;



    // For FCM notifications - stub, integrate later
    @Autowired
    private NotificationService notificationService;  // Assume exists

    public List<LostItem> getAll() {
        return lostItemRepository.findAll();
    }

    public LostItem report(LostItem item) {
        item.setReportedTime(new Timestamp(System.currentTimeMillis()));
        item.setStatus(ItemStatus.REPORTED);
        LostItem saved = lostItemRepository.save(item);
        // Notify depot/driver
        notificationService.notifyDepot(saved.getTrip().getBus().getId(), "New lost item reported: " + saved.getDescription());
        return saved;
    }

    public LostItem updateStatus(Long id, ItemStatus newStatus) {
        LostItem item = lostItemRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
        item.setStatus(newStatus);
        return lostItemRepository.save(item);
    }

    public List<LostItem> getForPassenger(Long passengerId) {
        return lostItemRepository.findByTripPassengerId(passengerId);
    }

    public List<LostItem> getForBus(Long busId) {
        return lostItemRepository.findByTripBusId(busId);
    }
}