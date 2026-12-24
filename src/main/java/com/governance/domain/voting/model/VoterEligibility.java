package com.governance.domain.voting.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "governance_voter_eligibility", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"votingEventId", "memberId"}),
    @UniqueConstraint(columnNames = {"votingEventId", "flatNumber"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoterEligibility extends BaseEntity {

    @Column(nullable = false)
    private UUID votingEventId;

    @Column(nullable = false)
    private Long memberId;

    private String memberName;

    @Column(nullable = false)
    private String flatNumber;

    private String voterType; // OWNER, TENANT, AUTHORIZED_PROXY

    @Builder.Default
    private boolean isEligible = true;

    @Builder.Default
    private boolean hasVoted = false;

    private LocalDateTime votedAt;
}
