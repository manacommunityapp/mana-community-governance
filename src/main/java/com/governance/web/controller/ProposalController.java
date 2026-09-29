package com.governance.web.controller;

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

    @GetMapping
    public ResponseEntity<List<GovernanceProposal>> getProposals(
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(proposalService.getAllProposals(communityId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceProposal> getProposal(@PathVariable UUID id) {
        GovernanceProposal p = proposalService.getProposalById(id);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(p);
    }

    @PostMapping
    public ResponseEntity<GovernanceProposal> submitProposal(@RequestBody GovernanceProposal proposal) {
        return ResponseEntity.ok(proposalService.submitProposal(proposal));
    }

    @PutMapping("/{id}/review")
    public ResponseEntity<GovernanceProposal> reviewProposal(
            @PathVariable UUID id,
            @RequestParam GovernanceProposal.ProposalStatus status,
            @RequestParam(required = false) String reviewerNotes,
            @RequestParam(required = false) UUID meetingId) {
        return ResponseEntity.ok(proposalService.reviewProposal(id, status, reviewerNotes, meetingId));
    }

    @PostMapping("/{id}/upvote")
    public ResponseEntity<GovernanceProposal> upvoteProposal(@PathVariable UUID id) {
        return ResponseEntity.ok(proposalService.upvoteProposal(id));
    }
}
