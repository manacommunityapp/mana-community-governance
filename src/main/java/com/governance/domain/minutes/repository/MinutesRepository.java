package com.governance.domain.minutes.repository;

import com.governance.domain.minutes.model.GovernanceMinutes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MinutesRepository extends JpaRepository<GovernanceMinutes, UUID> {
    List<GovernanceMinutes> findByCommunityIdOrderByMeetingDateDesc(String communityId);
    Optional<GovernanceMinutes> findByMeetingId(UUID meetingId);
}
