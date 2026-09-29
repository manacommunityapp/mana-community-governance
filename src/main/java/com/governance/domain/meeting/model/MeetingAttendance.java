package com.governance.domain.meeting.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "governance_meeting_attendance", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"meetingId", "memberId"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingAttendance extends BaseEntity {

    @Column(nullable = false)
    private UUID meetingId;

    @Column(nullable = false)
    private UUID memberId;

    private String memberName;
    private String flatNumber;
    private String memberRole; // OWNER, TENANT, PROXY_REPRESENTATIVE

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AttendanceMode attendanceMode = AttendanceMode.PHYSICAL; // PHYSICAL, ONLINE, PROXY

    private String proxyHolderName;
    private LocalDateTime checkInTime;

    @Builder.Default
    private boolean isConfirmed = true;

    public enum AttendanceMode {
        PHYSICAL, ONLINE, PROXY
    }
}
