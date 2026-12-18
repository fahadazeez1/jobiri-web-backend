package com.jobiri.job;

import java.util.List;
import java.util.Map;

/** What a candidate's browser gets. Applicants are counts only, by job id. */
public record PublicJobs(List<Job> jobs, List<JobSetup> setups, Map<String, Long> applicants) {
}
