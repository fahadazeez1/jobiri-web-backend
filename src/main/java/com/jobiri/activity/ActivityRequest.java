package com.jobiri.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActivityRequest(@NotBlank String icon, @NotBlank String tone, @NotBlank @Size(max = 500) String text, String candidateId) {
}
