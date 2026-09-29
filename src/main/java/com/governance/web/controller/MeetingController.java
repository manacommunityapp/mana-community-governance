package com.governance.web.controller;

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
            @RequestParam(defaultValue = "mana-residency-1") String communityId) {
        return ResponseEntity.ok(meetingService.getAllMeetings(communityId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernanceMeeting> getMeeting(@PathVariable UUID id) {
        GovernanceMeeting m = meetingService.getMeetingById(id);
        if (m == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(m);
    }

    @PostMapping
    public ResponseEntity<GovernanceMeeting> createMeeting(@RequestBody GovernanceMeeting meeting) {
        return ResponseEntity.ok(meetingService.createMeeting(meeting));
    }

    @PostMapping("/{meetingId}/attendance")
    public ResponseEntity<MeetingAttendance> confirmAttendance(
            @PathVariable UUID meetingId,
            @RequestParam UUID memberId,
            @RequestParam(defaultValue = "Resident Member") String memberName,
            @RequestParam(defaultValue = "B-402") String flatNumber,
            @RequestParam(defaultValue = "PHYSICAL") MeetingAttendance.AttendanceMode mode) {
        return ResponseEntity.ok(meetingService.confirmAttendance(meetingId, memberId, memberName, flatNumber, mode));
    }

    @PostMapping("/{meetingId}/agenda")
    public ResponseEntity<GovernanceMeeting> addAgendaItem(
            @PathVariable UUID meetingId,
            @RequestBody MeetingAgendaItem item) {
        return ResponseEntity.ok(meetingService.addAgendaItem(meetingId, item));
    }
}
