package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.governance.application.service.Member;
import com.governance.application.service.GovernanceVotingService;
import com.governance.domain.voting.model.VoterEligibility;
import com.governance.domain.voting.model.VotingEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/governance/voting")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VotingController {

    private final GovernanceVotingService votingService;

    @GetMapping
    public ResponseEntity<List<VotingEvent>> getVotingEvents(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        return ResponseEntity.ok(votingService.getAllVotingEvents(TenantAccessGuard.resolveCommunityId(principal, communityId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VotingEvent> getVotingEvent(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        VotingEvent ev = votingService.getVotingEventById(id);
        if (ev == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertSameCommunity(principal, ev.getCommunityId());
        return ResponseEntity.ok(ev);
    }

    @GetMapping("/{id}/voter-status")
    public ResponseEntity<VoterEligibility> getVoterStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        VotingEvent ev = votingService.getVotingEventById(id);
        if (ev == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertMember(principal, ev.getCommunityId());
        return votingService.getVoterStatus(id, TenantAccessGuard.userId(principal))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(VoterEligibility.builder().isEligible(true).hasVoted(false).build()));
    }

    @PostMapping("/{id}/cast")
    public ResponseEntity<Map<String, Object>> castVote(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam UUID selectedOptionId) {
        String receiptHash = votingService.castSecretVote(id, Member.of(principal), selectedOptionId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Your secret ballot has been recorded.",
                "receiptHash", receiptHash
        ));
    }
}
