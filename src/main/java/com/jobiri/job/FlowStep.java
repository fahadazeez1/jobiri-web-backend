package com.jobiri.job;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FlowStep(
        @NotBlank String id, @NotNull FlowStepType type, @NotBlank String name, String description, double passMark, NextStepRule next) {
}
