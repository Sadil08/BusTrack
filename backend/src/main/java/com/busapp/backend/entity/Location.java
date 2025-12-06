package com.busapp.backend.entity;

import jakarta.persistence.*;
import org.locationtech.jts.geom.Point;
import java.sql.Timestamp;

@Entity
@Table(name = "locations")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    @Column(columnDefinition = "geometry(POINT,4326)", nullable = false)
    private Point gps;

    @Column(nullable = false)
    private Timestamp timestamp;

    private Double speed;  // Optional, km/h

    // Getters/Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Bus getBus() { return bus; }
    public void setBus(Bus bus) { this.bus = bus; }
    public Point getGps() { return gps; }
    public void setGps(Point gps) { this.gps = gps; }
    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
    public Double getSpeed() { return speed; }
    public void setSpeed(Double speed) { this.speed = speed; }
}