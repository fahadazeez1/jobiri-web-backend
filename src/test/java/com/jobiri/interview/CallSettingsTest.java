package com.jobiri.interview;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CallSettingsTest {

    private final CallSettings settings = new CallSettings(10, 18, 3, 4, "");

    @ParameterizedTest
    @CsvSource({
        "2026-12-18T15:30:00+05:30, 2026-12-18T15:30:00+05:30",
        "2026-12-18T08:15:00+05:30, 2026-12-18T10:00:00+05:30",
        "2026-12-18T18:00:00+05:30, 2026-12-19T10:00:00+05:30",
        "2026-12-31T23:59:00+05:30, 2027-01-01T10:00:00+05:30",
    })
    void callsOnlyInTheHoursThatHrChose(String wanted, String expected) {
        assertThat(settings.firstAllowed(Instant.parse(wanted))).isEqualTo(Instant.parse(expected));
    }
}
