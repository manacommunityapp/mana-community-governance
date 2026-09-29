package com.governance.web.controller;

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
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(resolutionService.getAllResolutions(communityId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceResolution> getResolution(@PathVariable UUID id) {
        GovernanceResolution res = resolutionService.getResolutionById(id);
        if (res == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<GovernanceResolution> createResolution(@RequestBody GovernanceResolution resolution) {
        return ResponseEntity.ok(resolutionService.createResolution(resolution));
    }

    @PostMapping("/{id}/actions")
    public ResponseEntity<ResolutionActionItem> addActionItem(
            @PathVariable UUID id,
            @RequestBody ResolutionActionItem item) {
        return ResponseEntity.ok(resolutionService.addActionItem(id, item));
    }

    @PutMapping("/actions/{actionId}/status")
    public ResponseEntity<ResolutionActionItem> updateActionStatus(
            @PathVariable UUID actionId,
            @RequestParam ResolutionActionItem.ActionItemStatus status,
            @RequestParam(required = false) BigDecimal actualExpense,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(resolutionService.updateActionStatus(actionId, status, actualExpense, notes));
    }
}
