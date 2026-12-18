package com.jobiri.job;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record CreateJobRequest(
        @NotBlank String title, @NotBlank String department, @NotBlank String location, @NotBlank String workMode,
        @NotBlank String employmentType, @NotBlank String experience, @NotNull JobLevel level, String salary, LocalDate closesOn, @Min(1) int openings,
        String hiringManager, @NotBlank String description, List<String> responsibilities, List<String> requirements, List<String> perks,
        @NotEmpty List<String> skills, @NotNull List<@Valid FlowStep> steps, @Min(1) int shortlistSize) {
}
