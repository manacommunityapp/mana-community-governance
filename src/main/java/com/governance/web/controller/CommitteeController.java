package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.governance.application.service.Member;
import com.governance.application.service.GovernanceCommitteeService;
import com.governance.domain.committee.model.GovernanceCommittee;
import com.governance.domain.election.model.ElectionCandidate;
import com.governance.domain.election.model.GovernanceElection;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/governance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CommitteeController {

    private final GovernanceCommitteeService committeeService;

    @GetMapping("/committee/active")
    public ResponseEntity<GovernanceCommittee> getActiveCommittee(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        GovernanceCommittee committee = committeeService.getActiveCommittee(
                TenantAccessGuard.resolveCommunityId(principal, communityId));
        if (committee == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(committee);
    }

    @GetMapping("/elections")
    public ResponseEntity<List<GovernanceElection>> getElections(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        return ResponseEntity.ok(committeeService.getAllElections(TenantAccessGuard.resolveCommunityId(principal, communityId)));
    }

    @PostMapping("/elections/positions/{positionId}/nominate")
    public ResponseEntity<ElectionCandidate> nominateCandidate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID positionId,
            @RequestBody ElectionCandidate candidate) {
        return ResponseEntity.ok(committeeService.nominateCandidate(positionId, Member.of(principal), candidate));
    }

    @PostMapping("/elections/candidates/{candidateId}/vote")
    public ResponseEntity<ElectionCandidate> voteCandidate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID candidateId) {
        return ResponseEntity.ok(committeeService.castCandidateVote(candidateId, Member.of(principal)));
    }
}
