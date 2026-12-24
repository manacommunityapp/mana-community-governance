package com.governance.application.service;

import com.governance.domain.meeting.model.GovernanceMeeting;
import com.governance.domain.meeting.model.MeetingAgendaItem;
import com.governance.domain.meeting.model.MeetingAttendance;
import com.governance.domain.meeting.repository.AttendanceRepository;
import com.governance.domain.meeting.repository.MeetingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GovernanceMeetingService {

    private final MeetingRepository meetingRepository;
    private final AttendanceRepository attendanceRepository;
    private final DemoData demoData;

    @Transactional(readOnly = true)
    public List<GovernanceMeeting> getAllMeetings(Long communityId) {
        List<GovernanceMeeting> list = meetingRepository.findByCommunityIdOrderByMeetingDateDesc(communityId);
        if (list.isEmpty() && demoData.isFor(communityId)) {
            return List.of(seedSampleMeeting(communityId));
        }
        return list;
    }

    @Transactional(readOnly = true)
    public GovernanceMeeting getMeetingById(UUID id) {
        return meetingRepository.findById(id).orElse(null);
    }

    @Transactional
    public GovernanceMeeting createMeeting(Long communityId, GovernanceMeeting meeting) {
        meeting.setCommunityId(communityId);
        if (meeting.getTotalEligibleMembers() == null || meeting.getTotalEligibleMembers() <= 0) {
            meeting.setTotalEligibleMembers(850);
        }
        if (meeting.getQuorumPercentage() == null) {
            meeting.setQuorumPercentage(50.0);
        }
        int required = (int) Math.ceil(meeting.getTotalEligibleMembers() * (meeting.getQuorumPercentage() / 100.0));
        meeting.setQuorumRequiredCount(required);
        meeting.setCurrentAttendanceCount(0);
        meeting.setQuorumAchieved(false);
        return meetingRepository.save(meeting);
    }

    @Transactional
    public MeetingAttendance confirmAttendance(UUID meetingId, Member member, MeetingAttendance.AttendanceMode mode) {
        GovernanceMeeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + meetingId));

        MeetingAttendance attendance = attendanceRepository.findByMeetingIdAndMemberId(meetingId, member.userId())
                .orElseGet(() -> MeetingAttendance.builder()
                        .meetingId(meetingId)
                        .memberId(member.userId())
                        .memberName(member.name())
                        .flatNumber(member.flatNumber())
                        .attendanceMode(mode)
                        .checkInTime(LocalDateTime.now())
                        .isConfirmed(true)
                        .build());

        attendance.setCommunityId(meeting.getCommunityId());
        attendance.setAttendanceMode(mode);
        attendance.setCheckInTime(LocalDateTime.now());
        attendanceRepository.save(attendance);

        long count = attendanceRepository.countByMeetingId(meetingId);
        meeting.setCurrentAttendanceCount((int) count);
        meeting.setQuorumAchieved(meeting.getQuorumRequiredCount() != null && count >= meeting.getQuorumRequiredCount());
        meetingRepository.save(meeting);

        return attendance;
    }

    @Transactional
    public GovernanceMeeting addAgendaItem(UUID meetingId, MeetingAgendaItem item) {
        GovernanceMeeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + meetingId));
        item.setMeeting(meeting);
        meeting.getAgendaItems().add(item);
        return meetingRepository.save(meeting);
    }

    private GovernanceMeeting seedSampleMeeting(Long communityId) {
        GovernanceMeeting agm = GovernanceMeeting.builder()
                .title("Annual General Meeting (AGM) 2026")
                .meetingType(GovernanceMeeting.MeetingType.AGM)
                .meetingDate(LocalDate.now().plusDays(28))
                .meetingTime(LocalTime.of(10, 0))
                .venue("Community Central Clubhouse & Grand Lawn")
                .meetingMode("HYBRID")
                .onlineMeetingUrl("https://meet.mana.community/agm-2026")
                .expectedMembers(850)
                .totalEligibleMembers(850)
                .quorumRequiredCount(425)
                .quorumPercentage(50.0)
                .currentAttendanceCount(438)
                .quorumAchieved(true)
                .status(GovernanceMeeting.MeetingStatus.SCHEDULED)
                .noticeSummary("Official notice for Annual General Meeting 2026 to review financial accounts, elect 2026-2028 management committee, and vote on basement EV charging infrastructure.")
                .build();

        agm.setCommunityId(communityId);

        MeetingAgendaItem a1 = MeetingAgendaItem.builder().meeting(agm).displayOrder(1).title("1. Welcome Address & Quorum Verification").presenterName("President · Sandeep K.").durationMinutes(15).build();
        MeetingAgendaItem a2 = MeetingAgendaItem.builder().meeting(agm).displayOrder(2).title("2. Approval of Previous AGM 2025 Minutes").presenterName("Secretary · Rahul V.").durationMinutes(20).build();
        MeetingAgendaItem a3 = MeetingAgendaItem.builder().meeting(agm).displayOrder(3).title("3. Financial Statement & Audited Accounts 2025-26").presenterName("Treasurer · Priya M.").durationMinutes(45).build();
        MeetingAgendaItem a4 = MeetingAgendaItem.builder().meeting(agm).displayOrder(4).title("4. Major Proposal: Basement EV Fast-Charging Station Grid").presenterName("Infrastructure Sub-committee").durationMinutes(30).build();
        MeetingAgendaItem a5 = MeetingAgendaItem.builder().meeting(agm).displayOrder(5).title("5. Security System Access Control & ANPR Barrier Upgrade").presenterName("Security Marshal · Vikram R.").durationMinutes(30).build();
        MeetingAgendaItem a6 = MeetingAgendaItem.builder().meeting(agm).displayOrder(6).title("6. Election of Management Committee Office Bearers 2026-2028").presenterName("Returning Officer").durationMinutes(60).build();

        agm.getAgendaItems().addAll(List.of(a1, a2, a3, a4, a5, a6));
        return meetingRepository.save(agm);
    }
}
