package com.jobiri.interview;

import jakarta.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;
    private final RecordingService recordingService;

    @PostMapping
    public ResponseEntity<?> start(@Valid @RequestBody StartInterviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.start(request.candidateId()));
    }

    @GetMapping("/{interviewId}/status")
    public ResponseEntity<?> status(@PathVariable String interviewId) {
        return ResponseEntity.ok(Map.of("status", interviewService.status(interviewId)));
    }

    /** Reads one byte more than allowed at most, so a huge request cannot fill the memory. */
    @PostMapping("/{interviewId}/recording/{part}")
    public ResponseEntity<?> addRecordingPart(@PathVariable String interviewId, @PathVariable int part,
            @RequestParam(defaultValue = "CAMERA") RecordingKind kind, @RequestHeader(HttpHeaders.CONTENT_TYPE) MediaType type,
            InputStream body) throws IOException {
        recordingService.addPart(interviewId, kind, part, type, body.readNBytes(RecordingService.MAX_PART_BYTES + 1));
        return ResponseEntity.noContent().build();
    }

    /** Spring answers "range" requests by itself, so HR can jump to any moment. */
    @GetMapping("/{interviewId}/recording")
    public ResponseEntity<?> recording(@PathVariable String interviewId, @RequestParam(defaultValue = "CAMERA") RecordingKind kind) {
        InterviewSession session = recordingService.findRecorded(interviewId, kind);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(session.recording(kind).getType())).cacheControl(CacheControl.noStore())
                .body(recordingService.open(session, kind));
    }

    @PostMapping("/{interviewId}/events")
    public ResponseEntity<?> addEvent(@PathVariable String interviewId, @Valid @RequestBody SessionEventRequest request) {
        interviewService.addEvent(interviewId, request);
        return ResponseEntity.noContent().build();
    }
}
