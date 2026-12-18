package com.jobiri.candidate;

import com.jobiri.job.FlowStepType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import tools.jackson.databind.JsonNode;

/** One finished step. Only the fields of that step's type are filled in. */
public record StepRequest(
        @NotBlank String jobId, @NotBlank String name, @NotBlank @Email String email, String phone, @NotNull FlowStepType type,
        List<FormAnswer> formAnswers, JsonNode resumeReport, @PositiveOrZero @DecimalMax("10") Double testScore, JsonNode testAnswers,
        JsonNode coding, List<IntegrityFlag> flags, @Min(0) int tabSwitches) {
}
