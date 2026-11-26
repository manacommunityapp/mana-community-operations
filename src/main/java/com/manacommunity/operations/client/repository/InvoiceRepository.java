package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    long countByCommunityIdAndStatus(Long communityId, String status);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.communityId = :communityId AND i.dueDate < :today AND i.status != 'PAID'")
    long countOverdue(@Param("communityId") Long communityId, @Param("today") LocalDate today);

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i WHERE i.communityId = :communityId AND i.dueDate < :today AND i.status != 'PAID'")
    BigDecimal sumOverdueAmount(@Param("communityId") Long communityId, @Param("today") LocalDate today);

    List<Invoice> findByCommunityIdAndGeneratedAtBetween(Long communityId, LocalDateTime from, LocalDateTime to);

    List<Invoice> findByCommunityId(Long communityId);
}
