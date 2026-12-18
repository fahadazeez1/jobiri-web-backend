package com.jobiri.interview;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Things the candidate's browser notices during the interview. */
@Getter
@RequiredArgsConstructor
public enum SessionEvent {
    LEFT_WINDOW("left-window"),
    NO_FACE("no-face"),
    MANY_FACES("many-faces"),
    /** The camera check really started. Without this, no flags would look like a clean interview. */
    FACE_CHECK_ON("face-check-on");

    @JsonValue
    private final String value;
}
