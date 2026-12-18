package com.jobiri.interview;

import jakarta.validation.constraints.NotNull;

public record AgentStatusRequest(@NotNull InterviewStatus status) {
}
