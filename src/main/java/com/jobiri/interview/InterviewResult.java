package com.jobiri.interview;

import com.jobiri.candidate.IntegrityFlag;
import java.util.List;

/** What HR sees in the candidate report. */
public record InterviewResult(
        String mode, int durationSeconds, double overall, List<SkillRating> ratings, List<ScoredAnswer> answers, String risk,
        List<IntegrityFlag> flags, List<String> checksNotRun, String recordingId, String screenRecordingId, String summary) {
}
