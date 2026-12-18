package com.jobiri.candidate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** The email travels in the body, so it never ends up in a URL or a server log. */
public record AppliedRequest(@NotBlank @Email String email) {
}
