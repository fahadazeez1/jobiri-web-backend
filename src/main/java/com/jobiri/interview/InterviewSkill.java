package com.jobiri.interview;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InterviewSkill(String id, String name, double weight) {
}
