package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.EventCulturalEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CulturalEventRepository extends JpaRepository<EventCulturalEvent, Long> {
    List<EventCulturalEvent> findByCommunityIdOrderByEventDateDesc(Long communityId);
    List<EventCulturalEvent> findByCommunityIdOrderByDateAscStartTimeAscSortOrderAsc(Long communityId);
}
