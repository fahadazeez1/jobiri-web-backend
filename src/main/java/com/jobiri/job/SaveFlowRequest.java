package com.jobiri.job;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SaveFlowRequest(@NotNull List<@Valid FlowStep> steps, @Min(1) int shortlistSize, @Min(1) Integer suggestAfter, boolean publish) {
}
