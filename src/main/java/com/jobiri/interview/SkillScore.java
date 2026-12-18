package com.jobiri.interview;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.PositiveOrZero;

public record SkillScore(String skillId, @PositiveOrZero @DecimalMax("10") double score, String evidence) {
}
