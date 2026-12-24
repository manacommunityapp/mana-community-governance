package com.governance.domain.voting.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "governance_voting_options")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotingOption extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voting_event_id", nullable = false)
    @JsonBackReference
    private VotingEvent votingEvent;

    @Column(nullable = false)
    private String optionLabel; // e.g. "Approve", "Reject", "Abstain", "Vendor Option A"

    private String optionDescription;
    private Integer displayOrder;

    @Builder.Default
    private Integer voteCount = 0;

    @PrePersist
    void inheritCommunity() {
        if (getCommunityId() == null && votingEvent != null) {
            setCommunityId(votingEvent.getCommunityId());
        }
    }
}
