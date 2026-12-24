package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.governance.application.service.Member;
import com.governance.application.service.GovernanceMeetingService;
import com.governance.domain.meeting.model.GovernanceMeeting;
import com.governance.application.service.GovernanceProposalService;
import com.governance.domain.proposal.model.GovernanceProposal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/governance/proposals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProposalController {

    private final GovernanceProposalService proposalService;
    private final GovernanceMeetingService meetingService;

    @GetMapping
    public ResponseEntity<List<GovernanceProposal>> getProposals(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        return ResponseEntity.ok(proposalService.getAllProposals(TenantAccessGuard.resolveCommunityId(principal, communityId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceProposal> getProposal(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        GovernanceProposal p = proposalService.getProposalById(id);
        if (p == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertSameCommunity(principal, p.getCommunityId());
        return ResponseEntity.ok(p);
    }

    @PostMapping
    public ResponseEntity<GovernanceProposal> submitProposal(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody GovernanceProposal proposal) {
        return ResponseEntity.ok(proposalService.submitProposal(Member.of(principal), proposal));
    }

    @PutMapping("/{id}/review")
    public ResponseEntity<GovernanceProposal> reviewProposal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam GovernanceProposal.ProposalStatus status,
            @RequestParam(required = false) String reviewerNotes,
            @RequestParam(required = false) UUID meetingId) {
        GovernanceProposal p = proposalService.getProposalById(id);
        if (p == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertManagerOf(principal, p.getCommunityId());
        if (meetingId != null) {
            GovernanceMeeting meeting = meetingService.getMeetingById(meetingId);
            if (meeting == null || !meeting.getCommunityId().equals(p.getCommunityId())) {
                throw new IllegalArgumentException("Meeting not found: " + meetingId);
            }
        }
        return ResponseEntity.ok(proposalService.reviewProposal(id, status, reviewerNotes, meetingId));
    }

    @PostMapping("/{id}/upvote")
    public ResponseEntity<GovernanceProposal> upvoteProposal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        GovernanceProposal p = proposalService.getProposalById(id);
        if (p == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertMember(principal, p.getCommunityId());
        return ResponseEntity.ok(proposalService.upvoteProposal(id, Member.of(principal)));
    }
}
