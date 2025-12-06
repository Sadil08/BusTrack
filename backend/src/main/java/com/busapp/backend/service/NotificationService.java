package com.busapp.backend.service;

import com.busapp.backend.entity.LostItem.ItemStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;

@Service
public class NotificationService {

    //This is just a placeholder for notification logic
    public void sendNotification(String message) {
        // Placeholder for notification logic (e.g., email, SMS)
        System.out.println("Notification sent: " + message);
    }
    
    public void notifyLostItemStatusChange(Long itemId, ItemStatus newStatus) {
        String message = "Lost Item ID " + itemId + " status changed to " + newStatus;
        sendNotification(message);
    }

    public void notifyDepot(Long busId, String message) {
        // Placeholder for notifying depot/driver
        System.out.println("Notify depot for Bus ID " + busId + ": " + message);
    }

}
