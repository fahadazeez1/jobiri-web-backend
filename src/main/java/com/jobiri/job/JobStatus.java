package com.jobiri.job;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

public enum JobStatus {
    LIVE, DRAFT, CLOSED;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ENGLISH);
    }
}
