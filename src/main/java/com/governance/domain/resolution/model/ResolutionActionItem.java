package com.governance.domain.resolution.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "governance_action_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolutionActionItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolution_id", nullable = false)
    @JsonBackReference
    private GovernanceResolution resolution;

    @Column(nullable = false)
    private String title; // e.g. "Obtain vendor quotations for EV chargers"

    private String ownerName; // "Facility Manager / Arjun Rao"
    private String ownerRole; // "Facility Operations", "Treasurer"
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ActionItemStatus status = ActionItemStatus.OPEN; // OPEN, IN_PROGRESS, COMPLETED, ON_HOLD

    private BigDecimal estimatedBudget;
    private BigDecimal actualExpense;
    private String financeInvoiceRef;

    private String completionNotes;

    public enum ActionItemStatus {
        OPEN, IN_PROGRESS, COMPLETED, ON_HOLD
    }

    @PrePersist
    void inheritCommunity() {
        if (getCommunityId() == null && resolution != null) {
            setCommunityId(resolution.getCommunityId());
        }
    }
}
