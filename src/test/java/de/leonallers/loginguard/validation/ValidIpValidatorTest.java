package de.leonallers.loginguard.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

public class ValidIpValidatorTest {

    private final ValidIpValidator validator = new ValidIpValidator();

    @ParameterizedTest
    @ValueSource(strings = { "1.1.", "192.168.10.1.1", "", "1111", "ABC" })
    @DisplayName("Returns false for invalid ips")
    void invalidIps_returnsFalse(String ip) {
        assertThat(validator.isValid(ip, null)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "1.1.1.1", "192.168.1.10", "2001:db8::1", "2001:db8:0:0:0:0:0:1", "::1" })
    @DisplayName("Returns true for valid ips")
    void validIps_returnsTrue(String ip) {
        assertThat(validator.isValid(ip, null)).isTrue();
    }

}
