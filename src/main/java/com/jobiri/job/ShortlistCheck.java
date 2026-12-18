package com.jobiri.job;

/** Sent when something changed that may complete a job's suggestion. */
public record ShortlistCheck(String jobId) {
}
