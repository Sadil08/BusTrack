package com.busapp.backend.repository;

import com.busapp.backend.entity.Ticket;
import com.busapp.backend.entity.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByQrCode(String qrCode);

    List<Ticket> findByUserIdOrderByGeneratedAtDesc(Long userId);

    Page<Ticket> findByUserIdOrderByGeneratedAtDesc(Long userId, Pageable pageable);

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByUserIdAndStatus(Long userId, TicketStatus status);

    Optional<Ticket> findByTripId(Long tripId);
}
