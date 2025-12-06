package com.busapp.backend.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class TicketResponse {
    private Long id;
    private String qrCode;
    private String qrCodeImage; // Base64 encoded PNG
    private Long routeId;
    private String routeName;
    private Long fromStopId;
    private String fromStopName;
    private Long toStopId;
    private String toStopName;
    private BigDecimal fare;
    private String status;
    private Timestamp generatedAt;
    private Timestamp scannedAt;
    private Timestamp expiresAt;
    private Long busId;
    private String busNumberPlate;

    public TicketResponse() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getQrCodeImage() {
        return qrCodeImage;
    }

    public void setQrCodeImage(String qrCodeImage) {
        this.qrCodeImage = qrCodeImage;
    }

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public Long getFromStopId() {
        return fromStopId;
    }

    public void setFromStopId(Long fromStopId) {
        this.fromStopId = fromStopId;
    }

    public String getFromStopName() {
        return fromStopName;
    }

    public void setFromStopName(String fromStopName) {
        this.fromStopName = fromStopName;
    }

    public Long getToStopId() {
        return toStopId;
    }

    public void setToStopId(Long toStopId) {
        this.toStopId = toStopId;
    }

    public String getToStopName() {
        return toStopName;
    }

    public void setToStopName(String toStopName) {
        this.toStopName = toStopName;
    }

    public BigDecimal getFare() {
        return fare;
    }

    public void setFare(BigDecimal fare) {
        this.fare = fare;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Timestamp generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Timestamp getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(Timestamp scannedAt) {
        this.scannedAt = scannedAt;
    }

    public Timestamp getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Timestamp expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Long getBusId() {
        return busId;
    }

    public void setBusId(Long busId) {
        this.busId = busId;
    }

    public String getBusNumberPlate() {
        return busNumberPlate;
    }

    public void setBusNumberPlate(String busNumberPlate) {
        this.busNumberPlate = busNumberPlate;
    }
}
