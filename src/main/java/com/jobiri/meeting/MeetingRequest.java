package com.jobiri.meeting;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record MeetingRequest(
        @NotBlank String candidateId, @NotNull LocalDate date, @NotBlank @Pattern(regexp = "\\d{2}:\\d{2}") String time, @Min(1) int minutes,
        @NotBlank String round, @NotBlank String interviewer, @NotBlank String mode) {
}
