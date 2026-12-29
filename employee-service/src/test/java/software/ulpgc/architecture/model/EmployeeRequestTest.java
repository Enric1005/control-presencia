package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.EmployeeRequest;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeRequestTest {

    @Test
    void theNameHasBetween1And100Characters() {
        assertThat(withName("a".repeat(100)).hasValidName()).isTrue();
        assertThat(withName("a".repeat(101)).hasValidName()).isFalse();
        assertThat(withName(" ").hasValidName()).isFalse();
    }

    private EmployeeRequest withName(String name) {
        return new EmployeeRequest(name, "office", "ana@example.com", "password-1");
    }
}
