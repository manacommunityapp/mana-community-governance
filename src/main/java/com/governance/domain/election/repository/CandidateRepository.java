package com.governance.domain.election.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import com.governance.domain.election.model.ElectionCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CandidateRepository extends JpaRepository<ElectionCandidate, UUID> {
    List<ElectionCandidate> findByPositionId(UUID positionId);

    boolean existsByPositionIdAndMemberId(UUID positionId, Long memberId);

    /** Counted in the database, so that votes arriving together are not lost. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE ElectionCandidate c SET c.votesReceived = c.votesReceived + 1 WHERE c.id = :id")
    void addVote(@Param("id") UUID id);
}
