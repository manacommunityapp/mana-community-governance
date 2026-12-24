package com.governance.web.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.governance.application.service.Member;
import com.governance.application.service.GovernanceMeetingService;
import com.governance.domain.meeting.model.GovernanceMeeting;
import com.governance.domain.meeting.model.MeetingAgendaItem;
import com.governance.domain.meeting.model.MeetingAttendance;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/governance/meetings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MeetingController {

    private final GovernanceMeetingService meetingService;

    @GetMapping
    public ResponseEntity<List<GovernanceMeeting>> getMeetings(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId) {
        return ResponseEntity.ok(meetingService.getAllMeetings(TenantAccessGuard.resolveCommunityId(principal, communityId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceMeeting> getMeeting(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        GovernanceMeeting m = meetingService.getMeetingById(id);
        if (m == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertSameCommunity(principal, m.getCommunityId());
        return ResponseEntity.ok(m);
    }

    @PostMapping
    public ResponseEntity<GovernanceMeeting> createMeeting(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long communityId,
            @RequestBody GovernanceMeeting meeting) {
        Long target = TenantAccessGuard.resolveCommunityId(principal, communityId);
        TenantAccessGuard.assertManagerOf(principal, target);
        return ResponseEntity.ok(meetingService.createMeeting(target, meeting));
    }

    @PostMapping("/{meetingId}/attendance")
    public ResponseEntity<MeetingAttendance> confirmAttendance(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID meetingId,
            @RequestParam(defaultValue = "PHYSICAL") MeetingAttendance.AttendanceMode mode) {
        GovernanceMeeting m = meetingService.getMeetingById(meetingId);
        if (m == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertMember(principal, m.getCommunityId());
        return ResponseEntity.ok(meetingService.confirmAttendance(meetingId, Member.of(principal), mode));
    }

    @PostMapping("/{meetingId}/agenda")
    public ResponseEntity<GovernanceMeeting> addAgendaItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID meetingId,
            @RequestBody MeetingAgendaItem item) {
        GovernanceMeeting m = meetingService.getMeetingById(meetingId);
        if (m == null) return ResponseEntity.notFound().build();
        TenantAccessGuard.assertManagerOf(principal, m.getCommunityId());
        return ResponseEntity.ok(meetingService.addAgendaItem(meetingId, item));
    }
}
