package com.jobiri.interview;

import jakarta.validation.constraints.NotBlank;

public record StartInterviewRequest(@NotBlank String candidateId) {
}
