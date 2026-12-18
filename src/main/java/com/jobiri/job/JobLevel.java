package com.jobiri.job;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** How senior the job is. The AI writes easier or harder questions from this. */
@Getter
@RequiredArgsConstructor
public enum JobLevel {
    FRESHER("fresher", "Fresher", "No work experience. Ask only basic ideas from studies and simple everyday tasks."),
    ENTRY("entry", "Entry level", "Up to 1 year. Ask basic ideas and simple tasks they may have done in a project or internship."),
    JUNIOR("junior", "Junior", "1 to 3 years. Ask about common tools and simple real problems, not system design."),
    MID("mid", "Mid level", "3 to 6 years. Ask about real problems, choices between options, and their reasons."),
    SENIOR("senior", "Senior", "6 to 10 years. Ask hard questions about design, trade-offs, failures and guiding others."),
    EXPERT("expert", "Lead or expert", "10 years or more. Ask the hardest questions: architecture, scale, strategy and leading teams.");

    @JsonValue
    private final String value;
    private final String label;
    /** Tells the AI how hard the questions should be. */
    private final String difficulty;
}
