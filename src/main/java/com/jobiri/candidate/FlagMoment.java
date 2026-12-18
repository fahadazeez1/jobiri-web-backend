package com.jobiri.candidate;

/** When a flag was raised, in seconds since the interview started. The text is what a second voice said. */
public record FlagMoment(int at, String text) {
}
