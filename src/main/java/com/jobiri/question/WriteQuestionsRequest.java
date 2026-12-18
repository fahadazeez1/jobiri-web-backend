package com.jobiri.question;

import java.util.List;

/** Questions on HR's screen right now. The AI must not write them again. */
public record WriteQuestionsRequest(List<String> avoid) {
}
