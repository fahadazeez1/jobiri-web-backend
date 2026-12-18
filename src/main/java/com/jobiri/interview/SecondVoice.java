package com.jobiri.interview;

import jakarta.validation.constraints.Min;

/** Someone other than the candidate spoke. */
public record SecondVoice(@Min(0) int startsAt, String text) {
}
