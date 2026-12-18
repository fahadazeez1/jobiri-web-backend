package com.jobiri.interview;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.PositiveOrZero;

public record ScoredAnswer(
        String skillId, String question, String expected, String answer, String note, @PositiveOrZero @DecimalMax("10") double score,
        int startsAt) {
}
