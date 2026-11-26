package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.ParkingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {
    long countByCommunityIdAndExitTimeIsNull(Long communityId);
}
