package com.jobiri.seed;

import com.jobiri.job.Job;
import com.jobiri.job.JobSetup;

/** A live job with a very short AI interview, to try the whole flow quickly. */
public record QuickTest(Job job, JobSetup setup) {
}
