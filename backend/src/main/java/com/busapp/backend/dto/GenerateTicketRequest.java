package com.busapp.backend.dto;

public class GenerateTicketRequest {
    private Long routeId;
    private Long fromStopId;
    private Long toStopId;

    public GenerateTicketRequest() {
    }

    public GenerateTicketRequest(Long routeId, Long fromStopId, Long toStopId) {
        this.routeId = routeId;
        this.fromStopId = fromStopId;
        this.toStopId = toStopId;
    }

    // Getters and Setters
    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public Long getFromStopId() {
        return fromStopId;
    }

    public void setFromStopId(Long fromStopId) {
        this.fromStopId = fromStopId;
    }

    public Long getToStopId() {
        return toStopId;
    }

    public void setToStopId(Long toStopId) {
        this.toStopId = toStopId;
    }
}
