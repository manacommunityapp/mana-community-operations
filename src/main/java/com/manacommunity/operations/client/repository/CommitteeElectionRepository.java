package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.CommitteeElection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommitteeElectionRepository extends JpaRepository<CommitteeElection, Long> {
    List<CommitteeElection> findByCommunityIdAndStatus(Long communityId, String status);
}
