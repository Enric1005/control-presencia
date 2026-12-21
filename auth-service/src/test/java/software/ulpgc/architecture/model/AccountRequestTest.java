package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.AccountRequest;
import software.ulpgc.presence.architecture.model.Role;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AccountRequestTest {

    @Test
    void acceptsAnEmailWithUserAndDomain() {
        assertThat(requestWith("ana@example.com", "12345678").hasValidEmail()).isTrue();
    }

    @Test
    void rejectsAnEmailWithoutDomainOrWithSpaces() {
        assertThat(requestWith("ana", "12345678").hasValidEmail()).isFalse();
        assertThat(requestWith("ana@example", "12345678").hasValidEmail()).isFalse();
        assertThat(requestWith("ana maria@example.com", "12345678").hasValidEmail()).isFalse();
    }

    @Test
    void anEmailHasAtMost254Characters() {
        String domain = "@example.com";

        assertThat(requestWith("a".repeat(254 - domain.length()) + domain, "12345678").hasValidEmail()).isTrue();
        assertThat(requestWith("a".repeat(255 - domain.length()) + domain, "12345678").hasValidEmail()).isFalse();
    }

    @Test
    void aPasswordHasAtLeastEightCharacters() {
        assertThat(requestWith("ana@example.com", "12345678").hasValidPassword()).isTrue();
        assertThat(requestWith("ana@example.com", "1234567").hasValidPassword()).isFalse();
    }

    private static AccountRequest requestWith(String email, String password) {
        return new AccountRequest(email, password, Optional.empty(), Role.EMPLOYEE);
    }
}
