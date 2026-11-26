package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    long countByCommunityIdAndStatus(Long communityId, Ticket.TicketStatus status);
    List<Ticket> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
}
