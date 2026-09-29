package com.governance.domain.proposal.repository;

import com.governance.domain.proposal.model.GovernanceProposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProposalRepository extends JpaRepository<GovernanceProposal, UUID> {
    List<GovernanceProposal> findByCommunityIdOrderByCreatedAtDesc(String communityId);
    List<GovernanceProposal> findByCommunityIdAndStatus(String communityId, GovernanceProposal.ProposalStatus status);
    List<GovernanceProposal> findByCommunityIdAndCategory(String communityId, GovernanceProposal.ProposalCategory category);
}
