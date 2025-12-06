package com.busapp.backend.dto;

public class ScanQRRequest {
    private String qrCode;
    private Long busId;

    public ScanQRRequest() {
    }

    public ScanQRRequest(String qrCode, Long busId) {
        this.qrCode = qrCode;
        this.busId = busId;
    }

    // Getters and Setters
    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public Long getBusId() {
        return busId;
    }

    public void setBusId(Long busId) {
        this.busId = busId;
    }
}
