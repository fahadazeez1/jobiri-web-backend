package com.jobiri.note;

import com.jobiri.common.ConstantExtension;
import jakarta.validation.Valid;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final CandidateNoteRepository noteRepository;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(noteRepository.findByOrderByAtDesc());
    }

    @PostMapping
    public ResponseEntity<?> add(@Valid @RequestBody NoteRequest request) {
        CandidateNote note = new CandidateNote();
        note.setCandidateId(request.candidateId());
        note.setAuthor(ConstantExtension.ADMIN_NAME);
        note.setText(request.text().trim());
        note.setAt(Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(noteRepository.save(note));
    }
}
