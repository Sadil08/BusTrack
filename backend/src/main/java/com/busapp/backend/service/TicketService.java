package com.busapp.backend.service;

import com.busapp.backend.entity.*;
import com.busapp.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private WalletService walletService;

    @Autowired
    private QRCodeService qrCodeService;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private BusStopRepository busStopRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    private static final long TICKET_EXPIRATION_MS = 30 * 60 * 1000; // 30 minutes

    /**
     * Generate a new ticket for a trip
     */
    @Transactional
    public Ticket generateTicket(Long userId, Long routeId, Long fromStopId, Long toStopId) {
        // Validate inputs
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new RuntimeException("Route not found"));
        BusStop fromStop = busStopRepository.findById(fromStopId)
                .orElseThrow(() -> new RuntimeException("From stop not found"));
        BusStop toStop = busStopRepository.findById(toStopId)
                .orElseThrow(() -> new RuntimeException("To stop not found"));

        // Calculate fare (simple implementation - can be enhanced)
        BigDecimal fare = calculateFare(route, fromStop, toStop);

        // Check wallet balance
        if (!walletService.hasSufficientBalance(userId, fare)) {
            throw new RuntimeException("Insufficient wallet balance");
        }

        // Create ticket
        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setRoute(route);
        ticket.setFromStop(fromStop);
        ticket.setToStop(toStop);
        ticket.setFare(fare);
        ticket.setStatus(TicketStatus.GENERATED);

        // Set expiration (30 minutes from now)
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + TICKET_EXPIRATION_MS);
        ticket.setExpiresAt(expiresAt);

        // Save to get ID
        ticket = ticketRepository.save(ticket);

        // Generate QR code
        String qrContent = qrCodeService.generateQRCodeContent(
                ticket.getId(),
                userId,
                routeId,
                now.getTime());
        ticket.setQrCode(qrContent);

        // Deduct from wallet
        walletService.deduct(
                userId,
                fare,
                "Ticket for route " + route.getName(),
                "TICKET_" + ticket.getId());

        return ticketRepository.save(ticket);
    }

    /**
     * Scan and validate QR code (for bus scanners)
     */
    @Transactional
    public Ticket scanQRCode(String qrCode, Long busId) {
        // Validate QR code format and signature
        if (!qrCodeService.validateQRCode(qrCode)) {
            throw new RuntimeException("Invalid QR code signature");
        }

        // Find ticket by QR code
        Ticket ticket = ticketRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Check if already scanned
        if (ticket.getStatus() == TicketStatus.SCANNED || ticket.getStatus() == TicketStatus.USED) {
            throw new RuntimeException("Ticket already used");
        }

        // Check if expired
        if (ticket.getStatus() == TicketStatus.EXPIRED ||
                new Timestamp(System.currentTimeMillis()).after(ticket.getExpiresAt())) {
            ticket.setStatus(TicketStatus.EXPIRED);
            ticketRepository.save(ticket);
            throw new RuntimeException("Ticket has expired");
        }

        // Check if cancelled
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new RuntimeException("Ticket has been cancelled");
        }

        // Mark as scanned
        ticket.setStatus(TicketStatus.SCANNED);
        ticket.setScannedAt(new Timestamp(System.currentTimeMillis()));

        // Assign bus if provided
        if (busId != null) {
            Bus bus = new Bus();
            bus.setId(busId);
            ticket.setBus(bus);
        }

        // Create or update trip
        if (ticket.getTrip() == null) {
            Trip trip = new Trip();
            trip.setPassenger(ticket.getUser());
            trip.setBus(ticket.getBus());
            trip.setRoute(ticket.getRoute());
            trip.setStartTime(new Timestamp(System.currentTimeMillis()));
            trip.setConfirmed(true);
            trip = tripRepository.save(trip);
            ticket.setTrip(trip);
        }

        return ticketRepository.save(ticket);
    }

    /**
     * Get ticket by ID
     */
    public Ticket getTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    /**
     * Get user's tickets
     */
    public List<Ticket> getUserTickets(Long userId) {
        return ticketRepository.findByUserIdOrderByGeneratedAtDesc(userId);
    }

    /**
     * Get ticket by QR code
     */
    public Ticket getTicketByQRCode(String qrCode) {
        return ticketRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    /**
     * Cancel ticket and refund
     */
    @Transactional
    public Ticket cancelTicket(Long ticketId, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Verify ownership
        if (!ticket.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        // Check if can be cancelled (not scanned/used)
        if (ticket.getStatus() == TicketStatus.SCANNED || ticket.getStatus() == TicketStatus.USED) {
            throw new RuntimeException("Cannot cancel used ticket");
        }

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new RuntimeException("Ticket already cancelled");
        }

        // Refund to wallet
        walletService.refund(
                userId,
                ticket.getFare(),
                "Refund for cancelled ticket",
                "TICKET_" + ticketId);

        // Mark as cancelled
        ticket.setStatus(TicketStatus.CANCELLED);
        return ticketRepository.save(ticket);
    }

    /**
     * Calculate fare based on route and stops
     * This is a simple implementation - can be enhanced with fare matrix
     */
    private BigDecimal calculateFare(Route route, BusStop fromStop, BusStop toStop) {
        // TODO: Implement proper fare calculation based on:
        // - Distance between stops
        // - Route fare matrix
        // - Time of day
        // - User discounts

        // For now, return a simple base fare
        BigDecimal baseFare = new BigDecimal("50.00"); // LKR 50 base fare

        // If route has fare matrix, could parse it here
        String fareMatrix = route.getFareMatrix();
        if (fareMatrix != null && !fareMatrix.isEmpty()) {
            // TODO: Parse JSON fare matrix and calculate based on stops
        }

        return baseFare;
    }

    /**
     * Generate QR code image for ticket
     */
    public String generateQRCodeImage(Long ticketId) {
        Ticket ticket = getTicketById(ticketId);
        return qrCodeService.generateQRCodeImage(ticket.getQrCode());
    }
}
