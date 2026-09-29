package com.governance.domain.voting.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "governance_ballot_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BallotRecord extends BaseEntity {

    @Column(nullable = false)
    private UUID votingEventId;

    @Column(nullable = false)
    private UUID selectedOptionId;

    @Column(nullable = false)
    private String anonymousReceiptHash;

    private LocalDateTime submittedAt;
}
