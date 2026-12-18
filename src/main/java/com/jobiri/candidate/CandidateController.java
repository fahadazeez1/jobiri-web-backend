package com.jobiri.candidate;

import jakarta.validation.Valid;
import java.util.Collections;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;
    private final ShortlistService shortlistService;

    @GetMapping("/candidates")
    public ResponseEntity<?> findAll(@RequestParam(required = false) String jobId) {
        return ResponseEntity.ok(candidateService.findAll(jobId));
    }

    @GetMapping("/candidates/{candidateId}")
    public ResponseEntity<?> find(@PathVariable String candidateId) {
        return ResponseEntity.ok(candidateService.find(candidateId));
    }

    @PostMapping("/candidates/steps")
    public ResponseEntity<?> submitStep(@Valid @RequestBody StepRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidateService.submitStep(request));
    }

    @PutMapping("/candidates/{candidateId}/details")
    public ResponseEntity<?> saveDetails(@PathVariable String candidateId, @Valid @RequestBody DetailsRequest request) {
        return ResponseEntity.ok(candidateService.saveDetails(candidateId, request));
    }

    @PostMapping("/candidates/stage")
    public ResponseEntity<?> moveStage(@Valid @RequestBody MoveStageRequest request) {
        return ResponseEntity.ok(candidateService.moveStage(request));
    }

    @PostMapping("/candidates/{candidateId}/invite")
    public ResponseEntity<?> sendInviteNow(@PathVariable String candidateId) {
        return ResponseEntity.ok(candidateService.sendInviteNow(candidateId));
    }

    @PostMapping("/jobs/{jobId}/suggestion")
    public ResponseEntity<?> suggestNow(@PathVariable String jobId) {
        shortlistService.suggestNow(jobId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/public/jobs/{jobId}/applied")
    public ResponseEntity<?> hasApplied(@PathVariable String jobId, @Valid @RequestBody AppliedRequest request) {
        return ResponseEntity.ok(Map.of("applied", candidateService.hasApplied(jobId, request.email())));
    }

    @PostMapping("/public/jobs/{jobId}/verify")
    public ResponseEntity<?> verify(@PathVariable String jobId, @Valid @RequestBody VerifyRequest request) {
        return ResponseEntity.ok(Collections.singletonMap("candidate", candidateService.verify(jobId, request)));
    }
}
