package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.governance.application.service.GovernanceMinutesService;
import com.governance.domain.minutes.model.GovernanceMinutes;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/governance/minutes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MinutesController {

    private final GovernanceMinutesService minutesService;

    @GetMapping
    public ResponseEntity<List<GovernanceMinutes>> getMinutes(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        List<GovernanceMinutes> minutes =
                minutesService.getAllMinutes(TenantAccessGuard.resolveCommunityId(principal, communityId));
        if (!TenantAccessGuard.isManager(principal)) {
            minutes = minutes.stream().filter(GovernanceMinutes::isPublished).toList();
        }
        return ResponseEntity.ok(minutes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceMinutes> getMinutesById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        GovernanceMinutes min = minutesService.getMinutesById(id);
        if (min == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertSameCommunity(principal, min.getCommunityId());
        if (!min.isPublished()) TenantAccessGuard.assertManagerOf(principal, min.getCommunityId());
        return ResponseEntity.ok(min);
    }

    @PostMapping
    public ResponseEntity<GovernanceMinutes> saveMinutes(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId,
            @RequestBody GovernanceMinutes minutes) {
        Long target = TenantAccessGuard.resolveCommunityId(principal, communityId);
        TenantAccessGuard.assertManagerOf(principal, target);
        return ResponseEntity.ok(minutesService.saveMinutes(target, minutes));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<GovernanceMinutes> publishMinutes(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam String secretarySignature,
            @RequestParam String presidentSignature) {
        GovernanceMinutes min = minutesService.getMinutesById(id);
        if (min == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertManagerOf(principal, min.getCommunityId());
        return ResponseEntity.ok(minutesService.publishMinutes(id, secretarySignature, presidentSignature));
    }
}
