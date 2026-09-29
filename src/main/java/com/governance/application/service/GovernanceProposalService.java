package com.governance.application.service;

import com.governance.domain.proposal.model.GovernanceProposal;
import com.governance.domain.proposal.repository.ProposalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GovernanceProposalService {

    private final ProposalRepository proposalRepository;

    @Transactional(readOnly = true)
    public List<GovernanceProposal> getAllProposals(String communityId) {
        List<GovernanceProposal> list = proposalRepository.findByCommunityIdOrderByCreatedAtDesc(communityId);
        if (list.isEmpty()) {
            return seedSampleProposals(communityId);
        }
        return list;
    }

    @Transactional(readOnly = true)
    public GovernanceProposal getProposalById(UUID id) {
        return proposalRepository.findById(id).orElse(null);
    }

    @Transactional
    public GovernanceProposal submitProposal(GovernanceProposal proposal) {
        proposal.setStatus(GovernanceProposal.ProposalStatus.SUBMITTED);
        proposal.setSupportVotesCount(1);
        return proposalRepository.save(proposal);
    }

    @Transactional
    public GovernanceProposal reviewProposal(UUID proposalId, GovernanceProposal.ProposalStatus newStatus, String reviewerNotes, UUID meetingId) {
        GovernanceProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found: " + proposalId));
        proposal.setStatus(newStatus);
        if (reviewerNotes != null) proposal.setReviewerNotes(reviewerNotes);
        if (meetingId != null) proposal.setLinkedMeetingId(meetingId);
        return proposalRepository.save(proposal);
    }

    @Transactional
    public GovernanceProposal upvoteProposal(UUID proposalId) {
        GovernanceProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found: " + proposalId));
        proposal.setSupportVotesCount(proposal.getSupportVotesCount() + 1);
        return proposalRepository.save(proposal);
    }

    private List<GovernanceProposal> seedSampleProposals(String communityId) {
        GovernanceProposal p1 = GovernanceProposal.builder()
                .title("Install 12 Dedicated EV Fast-Charging Points in Basement Parking")
                .category(GovernanceProposal.ProposalCategory.INFRASTRUCTURE)
                .description("Proposes installation of 12 shared AC/DC fast chargers across Basements 1 & 2 with smart load balancing, RFID tag access, and automatic billing integrated into monthly maintenance.")
                .estimatedCost(BigDecimal.valueOf(850000.00))
                .fundingSource("Community Sinking Fund (70%) + Vendor Subsidy (30%)")
                .submittedByMemberId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
                .submittedByMemberName("Sandeep Kumar")
                .submittedByFlatNumber("B-402")
                .status(GovernanceProposal.ProposalStatus.APPROVED_FOR_AGENDA)
                .supportVotesCount(142)
                .reviewerNotes("Reviewed by Technical Committee. Feasibility confirmed with BESCOM sanctioned load. Scheduled for AGM 2026 voting.")
                .build();
        p1.setCommunityId(communityId);

        GovernanceProposal p2 = GovernanceProposal.builder()
                .title("Complete Solar Rooftop Photovoltaic Grid (100 kWp)")
                .category(GovernanceProposal.ProposalCategory.ENVIRONMENT)
                .description("Install rooftop solar panels across Towers A, B, and C to offset 65% of common area lighting, lifts, and water pumping energy costs with estimated 3.2 year payback period.")
                .estimatedCost(BigDecimal.valueOf(1400000.00))
                .fundingSource("Special Green Assessment & State Subsidy")
                .submittedByMemberId(UUID.fromString("22222222-2222-2222-2222-222222222222"))
                .submittedByMemberName("Dr. Anita Sen")
                .submittedByFlatNumber("A-701")
                .status(GovernanceProposal.ProposalStatus.UNDER_REVIEW)
                .supportVotesCount(89)
                .reviewerNotes("Under vendor tariff review with Tata Solar and Loom Solar.")
                .build();
        p2.setCommunityId(communityId);

        GovernanceProposal p3 = GovernanceProposal.builder()
                .title("Clubhouse Gym Equipment Upgrade & Acoustic Flooring")
                .category(GovernanceProposal.ProposalCategory.AMENITIES)
                .description("Replace aging multi-gym station, add 2 commercial treadmills, and install rubber acoustic tiles to prevent noise transfer to ground floor apartments.")
                .estimatedCost(BigDecimal.valueOf(320000.00))
                .fundingSource("Amenity Maintenance Reserve")
                .submittedByMemberId(UUID.fromString("33333333-3333-3333-3333-333333333333"))
                .submittedByMemberName("Arjun Mehta")
                .submittedByFlatNumber("C-104")
                .status(GovernanceProposal.ProposalStatus.SUBMITTED)
                .supportVotesCount(54)
                .build();
        p3.setCommunityId(communityId);

        return proposalRepository.saveAll(List.of(p1, p2, p3));
    }
}
