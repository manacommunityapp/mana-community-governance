package com.governance.domain.election.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;

import java.util.UUID;

/**
 * Records that a flat has voted for a position, never for whom. The unique keys are what enforce
 * one vote per flat, also when two votes arrive at once.
 */
@Entity
@Table(name = "governance_election_ballot_checkoffs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"positionId", "flatNumber"}),
    @UniqueConstraint(columnNames = {"positionId", "memberId"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ElectionBallotCheckoff extends BaseEntity {

    @Column(nullable = false)
    private UUID positionId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String flatNumber;
}
