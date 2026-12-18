package com.jobiri.interview;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Sent by the agent at the end. Answers and skills are filled in only when the status is completed.
 * noAnswer is true when a phone call did not reach the candidate, so the AI may call again.
 */
public record AgentResultRequest(
        @NotNull InterviewStatus status, @Min(0) int durationSeconds, @NotNull List<TranscriptLine> transcript,
        List<@Valid ScoredAnswer> answers, List<@Valid SkillScore> skills, String summary, String problem,
        List<@Valid SecondVoice> secondVoices, Boolean noAnswer) {
}
