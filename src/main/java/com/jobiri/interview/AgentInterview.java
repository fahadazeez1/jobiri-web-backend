package com.jobiri.interview;

import java.util.List;
import tools.jackson.databind.JsonNode;

/** Everything the agent needs to run one interview. The phone parts are null for video. */
public record AgentInterview(
        String interviewId, String candidateName, String jobTitle, String company, List<String> jobWords, JsonNode setup,
        String phoneNumber, String phoneTrunk) {
}
