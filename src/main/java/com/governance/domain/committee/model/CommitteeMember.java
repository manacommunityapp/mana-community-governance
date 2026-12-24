package com.governance.domain.committee.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "governance_committee_members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommitteeMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "committee_id", nullable = false)
    @JsonBackReference
    private GovernanceCommittee committee;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String memberName;

    private String flatNumber;
    private String roleTitle; // "President", "Secretary", "Treasurer", "Joint Secretary", "Committee Member"
    private String responsibilityDomain; // "Governance & Legal", "Finance", "Security", "Sports & Amenities"
    private String email;
    private String phone;

    @PrePersist
    void inheritCommunity() {
        if (getCommunityId() == null && committee != null) {
            setCommunityId(committee.getCommunityId());
        }
    }
}
