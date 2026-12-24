package com.governance.domain.election.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "governance_election_positions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ElectionPosition extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    @JsonBackReference
    private GovernanceElection election;

    @Column(nullable = false)
    private String positionTitle; // "President", "Secretary", "Treasurer", "Committee Member (2 Seats)"

    @Builder.Default
    private Integer seatsAvailable = 1;

    private String eligibilityCriteria;

    @OneToMany(mappedBy = "position", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonManagedReference
    private List<ElectionCandidate> candidates = new ArrayList<>();

    @PrePersist
    void inheritCommunity() {
        if (getCommunityId() == null && election != null) {
            setCommunityId(election.getCommunityId());
        }
    }
}
