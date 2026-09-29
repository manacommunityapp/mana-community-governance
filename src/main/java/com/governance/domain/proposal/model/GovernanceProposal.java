package com.governance.domain.proposal.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "governance_proposals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceProposal extends BaseEntity {

    @Column(nullable = false)
    private String title; // e.g. "Install EV charging stations in basement"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalCategory category;

    @Column(length = 4000, nullable = false)
    private String description;

    private BigDecimal estimatedCost; // e.g. 800000.00
    private String fundingSource; // "Community Sinking Fund", "Special Assessment", "Vendor Sponsored"
    private String supportingDocUrl;

    @Column(nullable = false)
    private UUID submittedByMemberId;
    private String submittedByMemberName;
    private String submittedByFlatNumber;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ProposalStatus status = ProposalStatus.SUBMITTED;

    private UUID linkedMeetingId;
    private UUID linkedVotingEventId;
    private UUID linkedResolutionId;

    private String reviewerNotes;

    @Builder.Default
    private Integer supportVotesCount = 0;

    public enum ProposalCategory {
        INFRASTRUCTURE,
        SECURITY,
        MAINTENANCE,
        FINANCE,
        PARKING,
        AMENITIES,
        ENVIRONMENT,
        EVENTS,
        TECHNOLOGY,
        VENDOR,
        POLICY,
        OTHER
    }

    public enum ProposalStatus {
        DRAFT,
        SUBMITTED,
        UNDER_REVIEW,
        APPROVED_FOR_AGENDA,
        PUBLISHED,
        VOTING,
        RESOLVED,
        REJECTED
    }
}
