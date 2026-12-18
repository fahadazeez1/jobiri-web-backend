package com.jobiri.note;

import jakarta.validation.constraints.NotBlank;

public record NoteRequest(@NotBlank String candidateId, @NotBlank String text) {
}
