package com.governance.domain.election.repository;

import com.governance.domain.election.model.GovernanceElection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ElectionRepository extends JpaRepository<GovernanceElection, UUID> {
    List<GovernanceElection> findByCommunityIdOrderByCreatedAtDesc(String communityId);
    List<GovernanceElection> findByCommunityIdAndStatus(String communityId, GovernanceElection.ElectionStatus status);
}
