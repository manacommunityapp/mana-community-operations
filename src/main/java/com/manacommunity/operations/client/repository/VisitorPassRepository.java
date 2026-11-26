package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.VisitorPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VisitorPassRepository extends JpaRepository<VisitorPass, Long> {
    long countByCommunityIdAndStatus(Long communityId, VisitorPass.PassStatus status);
}
