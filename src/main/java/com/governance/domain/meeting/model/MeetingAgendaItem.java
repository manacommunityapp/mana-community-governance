package com.governance.domain.meeting.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "governance_agenda_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingAgendaItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meeting_id", nullable = false)
    @JsonBackReference
    private GovernanceMeeting meeting;

    private Integer displayOrder;
    
    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private String presenterName;
    private Integer durationMinutes;
    private UUID linkedProposalId;

    @Builder.Default
    private String itemStatus = "PENDING"; // PENDING, DISCUSSED, VOTING, APPROVED, DEFERRED

    @PrePersist
    void inheritCommunity() {
        if (getCommunityId() == null && meeting != null) {
            setCommunityId(meeting.getCommunityId());
        }
    }
}
