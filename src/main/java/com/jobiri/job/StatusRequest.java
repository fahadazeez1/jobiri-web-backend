package com.jobiri.job;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull JobStatus status) {
}
