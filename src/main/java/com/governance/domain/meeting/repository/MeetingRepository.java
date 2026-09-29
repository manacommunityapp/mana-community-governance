package com.governance.domain.meeting.repository;

import com.governance.domain.meeting.model.GovernanceMeeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MeetingRepository extends JpaRepository<GovernanceMeeting, UUID> {
    List<GovernanceMeeting> findByCommunityIdOrderByMeetingDateDesc(String communityId);
    List<GovernanceMeeting> findByCommunityIdAndStatus(String communityId, GovernanceMeeting.MeetingStatus status);
}
