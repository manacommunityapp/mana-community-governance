package com.governance.domain.voting.repository;

import com.governance.domain.voting.model.VotingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VotingEventRepository extends JpaRepository<VotingEvent, UUID> {
    List<VotingEvent> findByCommunityIdOrderByCreatedAtDesc(String communityId);
    List<VotingEvent> findByCommunityIdAndStatus(String communityId, VotingEvent.VotingStatus status);
}
