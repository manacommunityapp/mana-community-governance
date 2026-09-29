package com.governance.domain.committee.repository;

import com.governance.domain.committee.model.GovernanceCommittee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommitteeRepository extends JpaRepository<GovernanceCommittee, UUID> {
    List<GovernanceCommittee> findByCommunityIdOrderByTermStartDesc(String communityId);
    Optional<GovernanceCommittee> findByCommunityIdAndIsActiveTrue(String communityId);
}
