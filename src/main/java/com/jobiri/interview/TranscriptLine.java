package com.jobiri.interview;

/** speaker is "ai" or "candidate". startsAt is seconds from the start. */
public record TranscriptLine(String speaker, String text, int startsAt) {
}
