package com.jobiri.interview;

import com.jobiri.common.ConstantExtension;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

/** When the AI may call, and how often. HR sets this with the phone script. */
public record CallSettings(int fromHour, int toHour, int attempts, int retryHours, String voicemail) {

    public boolean allows(Instant moment) {
        int hour = moment.atZone(ConstantExtension.CALLING_ZONE).getHour();
        return hour >= fromHour && hour < toHour;
    }

    /** The wanted moment, or the next opening when that falls outside the calling hours. */
    public Instant firstAllowed(Instant wanted) {
        if (allows(wanted)) {
            return wanted;
        }
        ZonedDateTime time = wanted.atZone(ConstantExtension.CALLING_ZONE);
        ZonedDateTime opening = time.truncatedTo(ChronoUnit.DAYS).withHour(fromHour);
        return (opening.isAfter(time) ? opening : opening.plusDays(1)).toInstant();
    }
}
