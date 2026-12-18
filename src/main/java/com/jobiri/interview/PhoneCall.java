package com.jobiri.interview;

import java.time.Instant;

/** The latest phone call to a candidate. retryAt is set when the AI will call again by itself. */
public record PhoneCall(String interviewId, InterviewStatus status, String problem, Instant createdAt, Instant retryAt) {
}
