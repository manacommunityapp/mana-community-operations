package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.AuditCategory;
import com.manacommunity.operations.client.model.AuditJournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditJournalRepository extends JpaRepository<AuditJournalEntry, Long> {
    List<AuditJournalEntry> findByCategoryAndCommunityId(AuditCategory category, Long communityId);
}
