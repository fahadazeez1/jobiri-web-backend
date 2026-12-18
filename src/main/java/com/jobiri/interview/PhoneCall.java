package com.jobiri.interview;

import java.time.Instant;

/**
 * One phone call to a candidate. retryAt is set when the AI will call again by itself.
 * talkSeconds is null when nobody picked up, and lastWords when the candidate said nothing.
 * notCalled is true when nobody was rung, because it was outside the calling hours.
 */
public record PhoneCall(
        String interviewId, InterviewStatus status, String problem, Instant createdAt, Instant retryAt, Integer talkSeconds, String lastWords,
        boolean notCalled) {
}
