package com.governance.domain.resolution.repository;

import com.governance.domain.resolution.model.GovernanceResolution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResolutionRepository extends JpaRepository<GovernanceResolution, UUID> {
    List<GovernanceResolution> findByCommunityIdOrderByPassedDateDesc(String communityId);
    Optional<GovernanceResolution> findByResolutionCode(String resolutionCode);
}
