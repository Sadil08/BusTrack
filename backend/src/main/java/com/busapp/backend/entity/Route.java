package com.busapp.backend.entity;

import jakarta.persistence.*;
import org.locationtech.jts.geom.LineString;
import java.sql.Timestamp;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "routes")
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String startLocation;

    @Column(nullable = false)
    private String endLocation;

    @ElementCollection
    private List<String> stops = new ArrayList<>();

    private Integer estimatedDuration; // Minutes

    // New enhanced fields
    @Column(name = "line_number", length = 50)
    private String lineNumber;

    @Column(name = "operating_hours", length = 100)
    private String operatingHours; // e.g., "05:00 - 23:00"

    @Column(name = "frequency")
    private Integer frequency; // Minutes between buses

    @Column(name = "fare_matrix", columnDefinition = "TEXT")
    private String fareMatrix; // JSON string with fare rules

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "route_polyline", columnDefinition = "geometry(LINESTRING,4326)")
    private LineString routePolyline; // Actual route path for map display

    @Column(name = "created_at", nullable = false, updatable = false)
    private Timestamp createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = new Timestamp(System.currentTimeMillis());
    }

    // Getters/Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public void setEndLocation(String endLocation) {
        this.endLocation = endLocation;
    }

    public List<String> getStops() {
        return stops;
    }

    public void setStops(List<String> stops) {
        this.stops = stops;
    }

    public Integer getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(Integer estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public String getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(String lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public String getFareMatrix() {
        return fareMatrix;
    }

    public void setFareMatrix(String fareMatrix) {
        this.fareMatrix = fareMatrix;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LineString getRoutePolyline() {
        return routePolyline;
    }

    public void setRoutePolyline(LineString routePolyline) {
        this.routePolyline = routePolyline;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}