package com.governance.web.controller;

import com.governance.application.service.GovernanceVaultService;
import com.governance.domain.records.model.GovernanceDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/governance/vault")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VaultController {

    private final GovernanceVaultService vaultService;

    @GetMapping
    public ResponseEntity<List<GovernanceDocument>> getDocuments(
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(vaultService.getAllDocuments(communityId));
    }

    @PostMapping
    public ResponseEntity<GovernanceDocument> uploadDocument(@RequestBody GovernanceDocument document) {
        return ResponseEntity.ok(vaultService.uploadDocument(document));
    }
}
