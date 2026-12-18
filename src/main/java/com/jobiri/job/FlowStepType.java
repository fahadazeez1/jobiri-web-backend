package com.jobiri.job;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FlowStepType {
    FORM("form"),
    RESUME_MATCH("resume-match"),
    ASSESSMENT("assessment"),
    CODING_TEST("coding-test"),
    AI_INTERVIEW("ai-interview"),
    HUMAN_INTERVIEW("human-interview");

    @JsonValue
    private final String value;
}
