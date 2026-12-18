package com.jobiri.candidate;

/** accepted is false when a must-have answer does not match. */
public record FormAnswer(String question, String answer, String mustAnswer, boolean accepted) {
}
