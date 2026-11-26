package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.CommitteeElection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GovernanceProposalRepository extends JpaRepository<CommitteeElection, Long> {
    long countByCommunityIdAndStatus(Long communityId, String status);
}
