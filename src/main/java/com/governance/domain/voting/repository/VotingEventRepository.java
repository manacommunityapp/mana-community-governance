package com.governance.domain.voting.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import com.governance.domain.voting.model.VotingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VotingEventRepository extends JpaRepository<VotingEvent, UUID> {
    List<VotingEvent> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
    List<VotingEvent> findByCommunityIdAndStatus(Long communityId, VotingEvent.VotingStatus status);

    /** Serialises ballots for one event, so that the tallies stay right. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM VotingEvent e WHERE e.id = :id")
    Optional<VotingEvent> findByIdForBallot(@Param("id") UUID id);
}
