package com.governance.domain.election.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "governance_election_candidates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ElectionCandidate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id", nullable = false)
    @JsonBackReference
    private ElectionPosition position;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String candidateName;

    private String flatNumber;
    private String profession;
    private String residentSinceYear;

    @Column(length = 2000)
    private String candidateStatement; // Vision / Manifesto

    private String manifestoDocUrl;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CandidateStatus status = CandidateStatus.NOMINATED; // NOMINATED, VERIFIED, APPROVED, WITHDRAWN, DISQUALIFIED

    @Builder.Default
    private Integer votesReceived = 0;

    @Builder.Default
    private boolean isWinner = false;

    public enum CandidateStatus {
        NOMINATED, VERIFIED, APPROVED, WITHDRAWN, DISQUALIFIED
    }

    @PrePersist
    void inheritCommunity() {
        if (getCommunityId() == null && position != null) {
            setCommunityId(position.getCommunityId());
        }
    }
}
