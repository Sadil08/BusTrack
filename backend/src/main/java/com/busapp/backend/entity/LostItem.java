package com.busapp.backend.entity;

import java.sql.Timestamp;
import jakarta.persistence.*;


@Entity
@Table(name = "lost_items")
public class LostItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;  // Link to trip for bus/route details

    @Column(nullable = false)
    private String description;

    private String photoUrl;  // URL from storage upload

    @Column(nullable = false)
    private Timestamp reportedTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status = ItemStatus.REPORTED;

    public enum ItemStatus {
        REPORTED, FOUND, RETURNED, LOST
    }


    // Getters/Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Trip getTrip() { return trip; }
    public void setTrip(Trip trip) { this.trip = trip; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public Timestamp getReportedTime() { return reportedTime; }
    public void setReportedTime(Timestamp reportedTime) { this.reportedTime = reportedTime; }
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
}

