package com.jobiri.interview;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SessionEventRequest(@NotNull SessionEvent type, @Min(0) @Max(86400) Integer at) {
}
