package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    long countByCommunityId(Long communityId);
}
