package com.jobiri.candidate;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record DetailsRequest(
        String city, String currentRole, double experienceYears, String noticePeriod, Double expectedCtc, @NotEmpty List<String> skills,
        String phone) {
}
