package com.jobiri.content;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
public class ContentController {

    private final ContentService contentService;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(contentService.findAll());
    }

    @GetMapping("/{name}")
    public ResponseEntity<?> find(@PathVariable String name) {
        return ResponseEntity.ok(contentService.find(name));
    }
}
