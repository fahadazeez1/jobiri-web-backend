package com.jobiri.meeting;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meetings")
@RequiredArgsConstructor
public class MeetingController {

    private final MeetingService meetingService;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(meetingService.findAll());
    }

    @PostMapping
    public ResponseEntity<?> schedule(@Valid @RequestBody MeetingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(meetingService.schedule(request));
    }

    @PutMapping("/{meetingId}/status")
    public ResponseEntity<?> setStatus(@PathVariable String meetingId, @Valid @RequestBody MeetingStatusRequest request) {
        return ResponseEntity.ok(meetingService.setStatus(meetingId, request.status()));
    }
}
