package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        return ResponseEntity.ok(vaultService.getAllDocuments(TenantAccessGuard.resolveCommunityId(principal, communityId)));
    }

    @PostMapping
    public ResponseEntity<GovernanceDocument> uploadDocument(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId,
            @RequestBody GovernanceDocument document) {
        Long target = TenantAccessGuard.resolveCommunityId(principal, communityId);
        TenantAccessGuard.assertManagerOf(principal, target);
        return ResponseEntity.ok(vaultService.uploadDocument(principal, target, document));
    }
}
