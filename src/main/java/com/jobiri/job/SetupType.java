package com.jobiri.job;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/** Each kind of question or rule HR writes for a job. */
public enum SetupType {
    INTERVIEW, ASSESSMENT, FORM, CODING, RESUME;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ENGLISH);
    }
}
