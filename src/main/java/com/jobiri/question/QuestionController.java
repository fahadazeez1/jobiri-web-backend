package com.jobiri.question;

import com.jobiri.job.JobService;
import com.jobiri.job.SetupType;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs/{jobId}/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final JobService jobService;

    /** Writes and saves the first questions of a new job. */
    @PostMapping
    public ResponseEntity<?> writeAll(@PathVariable String jobId) {
        return ResponseEntity.ok(questionService.writeAll(jobId));
    }

    /** Writes new questions of one kind. HR checks them before saving. */
    @PostMapping("/{type}")
    public ResponseEntity<?> write(@PathVariable String jobId, @PathVariable String type, @RequestBody WriteQuestionsRequest request) {
        SetupType setupType = jobService.setupType(type);
        return ResponseEntity.ok(Map.of("questions", questionService.write(jobId, setupType, Objects.requireNonNullElse(request.avoid(), List.of()))));
    }
}
