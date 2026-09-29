package com.governance.web.controller;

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
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(votingService.getAllVotingEvents(communityId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VotingEvent> getVotingEvent(@PathVariable UUID id) {
        VotingEvent ev = votingService.getVotingEventById(id);
        if (ev == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(ev);
    }

    @GetMapping("/{id}/voter-status")
    public ResponseEntity<VoterEligibility> getVoterStatus(
            @PathVariable UUID id,
            @RequestParam UUID memberId) {
        return votingService.getVoterStatus(id, memberId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(VoterEligibility.builder().isEligible(true).hasVoted(false).build()));
    }

    @PostMapping("/{id}/cast")
    public ResponseEntity<Map<String, Object>> castVote(
            @PathVariable UUID id,
            @RequestParam UUID memberId,
            @RequestParam(defaultValue = "B-402") String flatNumber,
            @RequestParam UUID selectedOptionId) {
        String receiptHash = votingService.castSecretVote(id, memberId, flatNumber, selectedOptionId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Your secret ballot has been recorded.",
                "receiptHash", receiptHash
        ));
    }
}
