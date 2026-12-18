package com.jobiri.candidate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerifyRequest(@NotBlank String name, @NotBlank @Email String email, @NotBlank String phone, @NotBlank String code) {
}
