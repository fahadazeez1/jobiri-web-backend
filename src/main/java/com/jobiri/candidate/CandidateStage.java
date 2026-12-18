package com.jobiri.candidate;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Each stage, with how a move to it looks in the activity feed. */
@Getter
@RequiredArgsConstructor
public enum CandidateStage {
    FORM_FAILED("form-failed", "form", "reject", "moved back to the form"),
    RESUME_FAILED("resume-failed", "file-search", "reject", "moved back to the resume step"),
    TEST_INVITED("test-invited", "form", "neutral", "sent back to the tests"),
    ASSESSMENT_FAILED("assessment-failed", "form", "reject", "moved back to the test stage"),
    CODING_FAILED("coding-failed", "code", "reject", "moved back to the coding test"),
    INTERVIEW_INVITED("interview-invited", "mail", "neutral", "invited to the AI interview"),
    INTERVIEW_FAILED("interview-failed", "audio", "reject", "did not pass the AI interview"),
    INTERVIEW_PASSED("interview-passed", "audio", "pass", "moved to passed interview"),
    SHORTLISTED("shortlisted", "star", "pass", "added to the shortlist"),
    SELECTED("selected", "trophy", "pass", "selected for the job"),
    NOT_SELECTED("not-selected", "stop", "reject", "marked as not selected");

    @JsonValue
    private final String value;
    private final String icon;
    private final String tone;
    private final String event;
}
