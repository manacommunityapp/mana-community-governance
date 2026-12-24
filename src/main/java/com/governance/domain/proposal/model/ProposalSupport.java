package com.governance.domain.proposal.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;

import java.util.UUID;

/** One member's support for a proposal; the unique key keeps it to one each. */
@Entity
@Table(name = "governance_proposal_supports", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"proposalId", "memberId"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProposalSupport extends BaseEntity {

    @Column(nullable = false)
    private UUID proposalId;

    @Column(nullable = false)
    private Long memberId;
}
