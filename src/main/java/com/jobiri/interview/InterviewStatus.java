package com.jobiri.interview;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/** INTERRUPTED and FAILED give no score, so the candidate may try again. */
public enum InterviewStatus {
    WAITING, LIVE, SCORING, COMPLETED, INTERRUPTED, FAILED;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ENGLISH);
    }

    public boolean isFinal() {
        return this == COMPLETED || this == INTERRUPTED || this == FAILED;
    }
}
