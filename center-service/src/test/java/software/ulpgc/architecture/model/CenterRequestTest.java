package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.CenterRequest;

import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CenterRequestTest {

    @Test
    void acceptsANameOfUpTo100Characters() {
        assertThat(requestNamed("Oficina").hasValidName()).isTrue();
        assertThat(requestNamed("a".repeat(100)).hasValidName()).isTrue();
        assertThat(requestNamed("a".repeat(101)).hasValidName()).isFalse();
    }

    @Test
    void rejectsABlankName() {
        assertThat(requestNamed("").hasValidName()).isFalse();
        assertThat(requestNamed("   ").hasValidName()).isFalse();
    }

    private CenterRequest requestNamed(String name) {
        return new CenterRequest(name, ZoneId.of("Atlantic/Canary"), Optional.empty());
    }
}
