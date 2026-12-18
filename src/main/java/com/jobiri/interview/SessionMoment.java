package com.jobiri.interview;

/** One thing the browser noticed, and when, in seconds since the interview started. */
public record SessionMoment(SessionEvent type, int at) {
}
