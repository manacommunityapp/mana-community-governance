package com.governance.domain.voting.repository;

import com.governance.domain.voting.model.BallotRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BallotRecordRepository extends JpaRepository<BallotRecord, UUID> {
    List<BallotRecord> findByVotingEventId(UUID votingEventId);
    long countByVotingEventId(UUID votingEventId);
}
