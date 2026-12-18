package com.jobiri.candidate;

import java.time.Instant;

/** The message that opens the next step. The step stays closed until sendAt. */
public record StepInvite(String stepName, Instant sendAt) {

    public boolean waiting() {
        return sendAt.isAfter(Instant.now());
    }
}
