package com.jobiri.interview;

import com.jobiri.common.ConstantExtension;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** For the interview agent only. Without the shared key, a candidate could send their own score. */
@RestController
@RequestMapping("/api/agent/interviews/{interviewId}")
public class AgentController {

    private final InterviewService interviewService;
    private final byte[] agentKey;

    public AgentController(InterviewService interviewService, @Value("${jobiri.agent-key}") String agentKey) {
        this.interviewService = interviewService;
        this.agentKey = agentKey.getBytes(StandardCharsets.UTF_8);
    }

    @ModelAttribute
    void checkKey(@RequestHeader(name = ConstantExtension.AGENT_KEY_HEADER, defaultValue = "") String key) {
        if (agentKey.length == 0 || !MessageDigest.isEqual(agentKey, key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "The agent key is missing or wrong");
        }
    }

    @GetMapping
    public ResponseEntity<?> find(@PathVariable String interviewId) {
        return ResponseEntity.ok(interviewService.findForAgent(interviewId));
    }

    @PutMapping("/status")
    public ResponseEntity<?> setStatus(@PathVariable String interviewId, @Valid @RequestBody AgentStatusRequest request) {
        interviewService.setStatus(interviewId, request.status());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/result")
    public ResponseEntity<?> finish(@PathVariable String interviewId, @Valid @RequestBody AgentResultRequest request) {
        interviewService.finish(interviewId, request);
        return ResponseEntity.noContent().build();
    }
}
