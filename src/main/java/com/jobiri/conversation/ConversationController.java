package com.jobiri.conversation;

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
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(conversationService.findAll());
    }

    @PostMapping("/messages")
    public ResponseEntity<?> send(@Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(conversationService.send(request));
    }

    @PutMapping("/{candidateId}/read")
    public ResponseEntity<?> markRead(@PathVariable String candidateId) {
        conversationService.markRead(candidateId);
        return ResponseEntity.noContent().build();
    }
}
