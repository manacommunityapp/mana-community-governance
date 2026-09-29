package com.governance.domain.resolution.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "governance_resolutions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceResolution extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String resolutionCode; // e.g. "RES-2026-0042"

    @Column(nullable = false)
    private String title;

    private UUID proposalId;
    private UUID meetingId;
    private UUID votingEventId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResolutionResult result; // APPROVED, REJECTED, DEFERRED

    @Column(length = 4000)
    private String resolutionSummary;

    private Integer votesFor;
    private Integer votesAgainst;
    private Integer votesAbstained;
    private Integer totalVotesCast;

    private LocalDate passedDate;
    private BigDecimal approvedBudget; // Linked to Finance budget
    private String financeBudgetCode; // e.g. "BDG-CAPEX-2026-04"

    @Builder.Default
    private boolean isPublished = true;

    @OneToMany(mappedBy = "resolution", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonManagedReference
    private List<ResolutionActionItem> actionItems = new ArrayList<>();

    public enum ResolutionResult {
        APPROVED, REJECTED, DEFERRED
    }
}
