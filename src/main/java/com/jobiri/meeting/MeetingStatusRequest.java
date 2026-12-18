package com.jobiri.meeting;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MeetingStatusRequest(@NotBlank @Pattern(regexp = "upcoming|done|cancelled") String status) {
}
