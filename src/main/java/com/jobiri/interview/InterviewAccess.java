package com.jobiri.interview;

/** What the browser needs to join the LiveKit room. */
public record InterviewAccess(String interviewId, String url, String token) {
}
