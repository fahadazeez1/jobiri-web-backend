package com.jobiri.job;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping("/jobs")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(jobService.findAll());
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<?> find(@PathVariable String jobId) {
        return ResponseEntity.ok(jobService.find(jobId));
    }

    @PostMapping("/jobs")
    public ResponseEntity<?> create(@Valid @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
    }

    @PutMapping("/jobs/{jobId}/flow")
    public ResponseEntity<?> saveFlow(@PathVariable String jobId, @Valid @RequestBody SaveFlowRequest request) {
        return ResponseEntity.ok(jobService.saveFlow(jobId, request));
    }

    @PutMapping("/jobs/{jobId}/status")
    public ResponseEntity<?> setStatus(@PathVariable String jobId, @Valid @RequestBody StatusRequest request) {
        return ResponseEntity.ok(jobService.setStatus(jobId, request.status()));
    }

    @GetMapping("/job-setups")
    public ResponseEntity<?> findSetups() {
        return ResponseEntity.ok(jobService.findSetups());
    }

    @PutMapping("/jobs/{jobId}/setups/{type}")
    public ResponseEntity<?> saveSetup(@PathVariable String jobId, @PathVariable String type, @RequestBody JsonNode content) {
        return ResponseEntity.ok(jobService.saveSetup(jobService.find(jobId).getId(), jobService.setupType(type), content));
    }

    @GetMapping("/public/jobs")
    public ResponseEntity<?> findPublic(@RequestParam(required = false) String jobId) {
        return ResponseEntity.ok(jobService.findPublic(jobId));
    }
}
