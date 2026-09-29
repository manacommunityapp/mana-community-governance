package com.governance.domain.voting.repository;

import com.governance.domain.voting.model.VoterEligibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoterEligibilityRepository extends JpaRepository<VoterEligibility, UUID> {
    List<VoterEligibility> findByVotingEventId(UUID votingEventId);
    Optional<VoterEligibility> findByVotingEventIdAndMemberId(UUID votingEventId, UUID memberId);
    Optional<VoterEligibility> findByVotingEventIdAndFlatNumber(UUID votingEventId, String flatNumber);
    long countByVotingEventId(UUID votingEventId);
    long countByVotingEventIdAndHasVotedTrue(UUID votingEventId);
}
