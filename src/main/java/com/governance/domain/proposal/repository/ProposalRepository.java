package com.governance.domain.proposal.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import com.governance.domain.proposal.model.GovernanceProposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProposalRepository extends JpaRepository<GovernanceProposal, UUID> {
    List<GovernanceProposal> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
    List<GovernanceProposal> findByCommunityIdAndStatus(Long communityId, GovernanceProposal.ProposalStatus status);
    List<GovernanceProposal> findByCommunityIdAndCategory(Long communityId, GovernanceProposal.ProposalCategory category);

    /** Counted in the database, so that upvotes arriving together are not lost. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE GovernanceProposal p SET p.supportVotesCount = p.supportVotesCount + 1 WHERE p.id = :id")
    void addSupport(@Param("id") UUID id);
}
