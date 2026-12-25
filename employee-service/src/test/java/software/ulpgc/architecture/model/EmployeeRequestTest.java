package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.EmployeeRequest;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeRequestTest {

    @Test
    void theCodeHasExactlySixDigits() {
        assertThat(withCode("000123").hasValidCode()).isTrue();
        assertThat(withCode("12345").hasValidCode()).isFalse();
        assertThat(withCode("1234567").hasValidCode()).isFalse();
        assertThat(withCode("A00123").hasValidCode()).isFalse();
        assertThat(withCode("").hasValidCode()).isFalse();
    }

    @Test
    void theNameHasBetween1And100Characters() {
        assertThat(withName("a".repeat(100)).hasValidName()).isTrue();
        assertThat(withName("a".repeat(101)).hasValidName()).isFalse();
        assertThat(withName(" ").hasValidName()).isFalse();
    }

    private EmployeeRequest withCode(String code) {
        return new EmployeeRequest(code, "Ana", "office", "ana@example.com", "password-1");
    }

    private EmployeeRequest withName(String name) {
        return new EmployeeRequest("000123", name, "office", "ana@example.com", "password-1");
    }
}
