package com.governance.domain.meeting.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "governance_meetings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceMeeting extends BaseEntity {

    @Column(nullable = false)
    private String title; // "AGM 2026", "EGM: Security Upgrade"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MeetingType meetingType; // AGM, EGM, SPECIAL, COMMITTEE

    private LocalDate meetingDate;
    private LocalTime meetingTime;
    private String venue; // "Community Clubhouse"
    private String meetingMode; // "HYBRID", "PHYSICAL", "ONLINE"
    private String onlineMeetingUrl;

    private Integer expectedMembers;
    private Integer totalEligibleMembers;
    private Integer quorumRequiredCount;
    private Double quorumPercentage; // e.g. 50.0

    @Builder.Default
    private boolean quorumAchieved = false;

    private Integer currentAttendanceCount;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MeetingStatus status = MeetingStatus.SCHEDULED; // DRAFT, NOTICE_SENT, SCHEDULED, IN_PROGRESS, CONCLUDED, ADJOURNED, CANCELLED

    @Column(length = 2000)
    private String noticeSummary;

    @OneToMany(mappedBy = "meeting", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    @JsonManagedReference
    private List<MeetingAgendaItem> agendaItems = new ArrayList<>();

    public enum MeetingType {
        AGM, EGM, SPECIAL, COMMITTEE
    }

    public enum MeetingStatus {
        DRAFT, NOTICE_SENT, SCHEDULED, IN_PROGRESS, CONCLUDED, ADJOURNED, CANCELLED
    }
}
