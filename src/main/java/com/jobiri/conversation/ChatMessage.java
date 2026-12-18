package com.jobiri.conversation;

import java.time.Instant;

/** from is "hr" or "candidate". */
public record ChatMessage(String from, String text, Instant at) {
}
