package com.governance.domain.proposal.repository;

import com.governance.domain.proposal.model.ProposalSupport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProposalSupportRepository extends JpaRepository<ProposalSupport, UUID> {
    boolean existsByProposalIdAndMemberId(UUID proposalId, Long memberId);
}
