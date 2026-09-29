package com.governance.web.controller;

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
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(minutesService.getAllMinutes(communityId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceMinutes> getMinutesById(@PathVariable UUID id) {
        GovernanceMinutes min = minutesService.getMinutesById(id);
        if (min == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(min);
    }

    @PostMapping
    public ResponseEntity<GovernanceMinutes> saveMinutes(@RequestBody GovernanceMinutes minutes) {
        return ResponseEntity.ok(minutesService.saveMinutes(minutes));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<GovernanceMinutes> publishMinutes(
            @PathVariable UUID id,
            @RequestParam String secretarySignature,
            @RequestParam String presidentSignature) {
        return ResponseEntity.ok(minutesService.publishMinutes(id, secretarySignature, presidentSignature));
    }
}
