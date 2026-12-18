package com.jobiri.conversation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SendMessageRequest(@NotEmpty List<String> candidateIds, @NotBlank String text) {
}
