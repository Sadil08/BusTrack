package com.busapp.backend.controller;

import com.busapp.backend.dto.ScanQRRequest;
import com.busapp.backend.dto.TicketResponse;
import com.busapp.backend.entity.Ticket;
import com.busapp.backend.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/scanner")
public class ScannerController {

    @Autowired
    private TicketService ticketService;

    /**
     * Scan QR code (for bus scanners/drivers)
     * POST /scanner/scan
     */
    @PostMapping("/scan")
    public ResponseEntity<Map<String, Object>> scanQRCode(@RequestBody ScanQRRequest request) {
        try {
            Ticket ticket = ticketService.scanQRCode(request.getQrCode(), request.getBusId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Ticket validated successfully");

            Map<String, Object> ticketInfo = new HashMap<>();
            ticketInfo.put("id", ticket.getId());
            ticketInfo.put("passengerName", ticket.getUser().getUsername());
            ticketInfo.put("route", ticket.getRoute().getName());
            ticketInfo.put("fromStop", ticket.getFromStop() != null ? ticket.getFromStop().getName() : null);
            ticketInfo.put("toStop", ticket.getToStop() != null ? ticket.getToStop().getName() : null);
            ticketInfo.put("fare", ticket.getFare());
            ticketInfo.put("status", ticket.getStatus().toString());

            response.put("ticket", ticketInfo);

            if (ticket.getTrip() != null) {
                Map<String, Object> tripInfo = new HashMap<>();
                tripInfo.put("id", ticket.getTrip().getId());
                tripInfo.put("status", "IN_PROGRESS");
                response.put("trip", tripInfo);
            }

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Get active passengers on bus
     * GET /scanner/bus/{busId}/passengers
     */
    @GetMapping("/bus/{busId}/passengers")
    public ResponseEntity<Map<String, Object>> getActiveTPassengers(@PathVariable Long busId) {
        // TODO: Implement query for active trips on this bus
        Map<String, Object> response = new HashMap<>();
        response.put("busId", busId);
        response.put("activePassengers", 0);
        response.put("message", "Feature coming soon");

        return ResponseEntity.ok(response);
    }
}
