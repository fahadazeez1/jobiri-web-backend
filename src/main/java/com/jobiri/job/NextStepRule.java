package com.jobiri.job;

/** goTo is a later step's id, "review" to wait for HR, or null to follow the order. "when" is now, after or at. */
public record NextStepRule(String goTo, String when, int amount, String unit, String time) {

    public static final NextStepRule DEFAULT = new NextStepRule(null, "now", 1, "hours", "09:00");
}
