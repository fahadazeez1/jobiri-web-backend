package com.jobiri.interview;

import jakarta.validation.constraints.NotBlank;

public record PhoneCallRequest(@NotBlank String phone) {
}
