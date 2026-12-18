package com.jobiri.candidate;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record MoveStageRequest(@NotEmpty List<String> candidateIds, @NotNull CandidateStage stage) {
}
