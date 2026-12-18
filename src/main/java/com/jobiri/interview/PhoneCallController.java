package com.jobiri.interview;

import jakarta.validation.Valid;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidates/{candidateId}/phone-call")
@RequiredArgsConstructor
public class PhoneCallController {

    private final PhoneCallService phoneCallService;

    @PostMapping
    public ResponseEntity<?> call(@PathVariable String candidateId, @Valid @RequestBody PhoneCallRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(phoneCallService.call(candidateId, request.phone()));
    }

    /** Called by the candidate's own page, so it never takes a phone number. */
    @PostMapping("/arrival")
    public ResponseEntity<?> callOnArrival(@PathVariable String candidateId, @RequestParam(defaultValue = "false") boolean again) {
        return ResponseEntity.ok(phoneCallService.callOnArrival(candidateId, again));
    }

    @GetMapping
    public ResponseEntity<?> latest(@PathVariable String candidateId) {
        return ResponseEntity.ok(Collections.singletonMap("call", phoneCallService.latest(candidateId)));
    }
}
