package com.governance.web.controller;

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
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(committeeService.getActiveCommittee(communityId));
    }

    @GetMapping("/elections")
    public ResponseEntity<List<GovernanceElection>> getElections(
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(committeeService.getAllElections(communityId));
    }

    @PostMapping("/elections/positions/{positionId}/nominate")
    public ResponseEntity<ElectionCandidate> nominateCandidate(
            @PathVariable UUID positionId,
            @RequestBody ElectionCandidate candidate) {
        return ResponseEntity.ok(committeeService.nominateCandidate(positionId, candidate));
    }

    @PostMapping("/elections/candidates/{candidateId}/vote")
    public ResponseEntity<ElectionCandidate> voteCandidate(@PathVariable UUID candidateId) {
        return ResponseEntity.ok(committeeService.castCandidateVote(candidateId));
    }
}
