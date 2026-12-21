package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.PasswordChange;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordChangeTest {

    @Test
    void theNewPasswordHasAtLeastEightCharacters() {
        assertThat(new PasswordChange("old", "12345678").hasValidNewPassword()).isTrue();
        assertThat(new PasswordChange("old", "1234567").hasValidNewPassword()).isFalse();
    }
}
