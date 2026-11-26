package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.EventCulturalEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CulturalRegistrationRepository extends JpaRepository<EventCulturalEvent, Long> {
    long countByCommunityId(Long communityId);
    List<EventCulturalEvent> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
}
