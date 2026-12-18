package com.jobiri.common;

import java.time.ZoneId;

public final class ConstantExtension {

    public static final String ORGANISATION = "TechNova Solutions";
    public static final String ADMIN_NAME = "Priya Sharma";
    public static final String DEMO_OTP = "123456";
    public static final String REVIEW = "review";
    public static final String DEFAULT_SOURCE = "Career page";
    public static final int MAX_ACTIVITIES = 40;
    public static final int MAX_INTERVIEW_ATTEMPTS = 3;
    public static final int MAX_SCORE = 10;
    public static final int SHORT_ID = 8;

    public static final String CONTENT_DEFAULT_INTERVIEW = "defaultInterview";
    public static final String CONTENT_LOOKUPS = "lookups";
    public static final String LOOKUP_JOB_LEVEL = "jobLevel";
    public static final String LOOKUP_INTEGRITY_CHECK = "integrityCheck";

    public static final String AGENT_NAME = "jobiri-interviewer";
    public static final String AGENT_KEY_HEADER = "X-Agent-Key";

    /** Every sample candidate has a number like this. They are made up, so they must never be called. */
    public static final String SAMPLE_PHONE_START = "+9190000";
    public static final ZoneId CALLING_ZONE = ZoneId.of("Asia/Kolkata");

    private ConstantExtension() {
    }
}
