package com.governance.domain.election.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "governance_elections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceElection extends BaseEntity {

    @Column(nullable = false)
    private String title; // e.g. "Management Committee Election 2026-2028"

    private LocalDate nominationStartDate;
    private LocalDate nominationEndDate;
    private LocalDate verificationDate;
    private LocalDate votingStartDate;
    private LocalDate votingEndDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ElectionStatus status = ElectionStatus.NOMINATION_OPEN;

    private String returningOfficerName; // Election in-charge
    private String rulesSummary;

    @OneToMany(mappedBy = "election", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonManagedReference
    private List<ElectionPosition> positions = new ArrayList<>();

    public enum ElectionStatus {
        DRAFT,
        NOMINATION_OPEN,
        UNDER_VERIFICATION,
        CANDIDATES_PUBLISHED,
        VOTING_ACTIVE,
        COUNTING,
        RESULTS_DECLARED,
        COMPLETED
    }
}
