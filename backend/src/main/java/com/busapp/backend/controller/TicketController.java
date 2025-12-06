package com.busapp.backend.controller;

import com.busapp.backend.dto.*;
import com.busapp.backend.entity.Ticket;
import com.busapp.backend.security.JwtUtil;
import com.busapp.backend.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Generate a new ticket
     * POST /tickets/generate
     */
    @PostMapping("/generate")
    public ResponseEntity<TicketResponse> generateTicket(
            @RequestBody GenerateTicketRequest request,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);

        Ticket ticket = ticketService.generateTicket(
                userId,
                request.getRouteId(),
                request.getFromStopId(),
                request.getToStopId());

        // Generate QR code image
        String qrCodeImage = ticketService.generateQRCodeImage(ticket.getId());

        TicketResponse response = mapTicketToResponse(ticket);
        response.setQrCodeImage(qrCodeImage);

        return ResponseEntity.ok(response);
    }

    /**
     * Get ticket by ID
     * GET /tickets/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicket(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        Ticket ticket = ticketService.getTicketById(id);

        // Verify ownership
        if (!ticket.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        // Generate QR code image
        String qrCodeImage = ticketService.generateQRCodeImage(ticket.getId());

        TicketResponse response = mapTicketToResponse(ticket);
        response.setQrCodeImage(qrCodeImage);

        return ResponseEntity.ok(response);
    }

    /**
     * Get current user's tickets
     * GET /tickets
     */
    @GetMapping
    public ResponseEntity<List<TicketResponse>> getUserTickets(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        List<Ticket> tickets = ticketService.getUserTickets(userId);

        List<TicketResponse> responses = tickets.stream()
                .map(this::mapTicketToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * Get ticket by QR code
     * GET /tickets/qr/{qrCode}
     */
    @GetMapping("/qr/{qrCode}")
    public ResponseEntity<TicketResponse> getTicketByQRCode(@PathVariable String qrCode) {
        Ticket ticket = ticketService.getTicketByQRCode(qrCode);
        TicketResponse response = mapTicketToResponse(ticket);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel ticket and get refund
     * POST /tickets/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelTicket(
            @PathVariable Long id,
            HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);
        Ticket ticket = ticketService.cancelTicket(id, userId);

        Map<String, Object> response = new HashMap<>();
        response.put("ticket", mapTicketToResponse(ticket));
        response.put("message", "Ticket cancelled and refund processed");

        return ResponseEntity.ok(response);
    }

    // Helper methods
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("User not authenticated");
    }

    private TicketResponse mapTicketToResponse(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setQrCode(ticket.getQrCode());
        response.setRouteId(ticket.getRoute().getId());
        response.setRouteName(ticket.getRoute().getName());

        if (ticket.getFromStop() != null) {
            response.setFromStopId(ticket.getFromStop().getId());
            response.setFromStopName(ticket.getFromStop().getName());
        }

        if (ticket.getToStop() != null) {
            response.setToStopId(ticket.getToStop().getId());
            response.setToStopName(ticket.getToStop().getName());
        }

        response.setFare(ticket.getFare());
        response.setStatus(ticket.getStatus().toString());
        response.setGeneratedAt(ticket.getGeneratedAt());
        response.setScannedAt(ticket.getScannedAt());
        response.setExpiresAt(ticket.getExpiresAt());

        if (ticket.getBus() != null) {
            response.setBusId(ticket.getBus().getId());
            response.setBusNumberPlate(ticket.getBus().getNumberPlate());
        }

        return response;
    }
}
