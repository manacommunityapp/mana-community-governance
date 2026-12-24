package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.governance.application.service.GovernanceResolutionService;
import com.governance.domain.resolution.model.GovernanceResolution;
import com.governance.domain.resolution.model.ResolutionActionItem;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/governance/resolutions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ResolutionController {

    private final GovernanceResolutionService resolutionService;

    @GetMapping
    public ResponseEntity<List<GovernanceResolution>> getResolutions(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        return ResponseEntity.ok(resolutionService.getAllResolutions(TenantAccessGuard.resolveCommunityId(principal, communityId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceResolution> getResolution(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        GovernanceResolution res = resolutionService.getResolutionById(id);
        if (res == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertSameCommunity(principal, res.getCommunityId());
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<GovernanceResolution> createResolution(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId,
            @RequestBody GovernanceResolution resolution) {
        Long target = TenantAccessGuard.resolveCommunityId(principal, communityId);
        TenantAccessGuard.assertManagerOf(principal, target);
        return ResponseEntity.ok(resolutionService.createResolution(target, resolution));
    }

    @PostMapping("/{id}/actions")
    public ResponseEntity<ResolutionActionItem> addActionItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @RequestBody ResolutionActionItem item) {
        GovernanceResolution res = resolutionService.getResolutionById(id);
        if (res == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertManagerOf(principal, res.getCommunityId());
        return ResponseEntity.ok(resolutionService.addActionItem(id, item));
    }

    @PutMapping("/actions/{actionId}/status")
    public ResponseEntity<ResolutionActionItem> updateActionStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID actionId,
            @RequestParam ResolutionActionItem.ActionItemStatus status,
            @RequestParam(required = false) BigDecimal actualExpense,
            @RequestParam(required = false) String notes) {
        ResolutionActionItem existing = resolutionService.getActionItemById(actionId);
        if (existing == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertManagerOf(principal, existing.getCommunityId());
        return ResponseEntity.ok(resolutionService.updateActionStatus(actionId, status, actualExpense, notes));
    }
}
