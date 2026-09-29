package com.governance.domain.election.repository;

import com.governance.domain.election.model.ElectionCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CandidateRepository extends JpaRepository<ElectionCandidate, UUID> {
    List<ElectionCandidate> findByPositionId(UUID positionId);
}
