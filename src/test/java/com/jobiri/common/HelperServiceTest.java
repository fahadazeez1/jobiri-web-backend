package com.jobiri.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.server.ResponseStatusException;

class HelperServiceTest {

    private final HelperService helper = new HelperService();

    @ParameterizedTest
    @ValueSource(strings = {"+91 91234 56789", "919123456789", "09123456789", "9123456789", "(91234) 56-789"})
    void understandsTheUsualWaysToWriteAnIndianMobile(String phone) {
        assertThat(helper.toIndianMobile(phone)).isEqualTo("+919123456789");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "12345", "+1 415 555 0100", "1900123456", "+44 7911 123456", "91234567890123"})
    void refusesEverythingElse(String phone) {
        assertThatThrownBy(() -> helper.toIndianMobile(phone)).isInstanceOf(ResponseStatusException.class);
    }
}
