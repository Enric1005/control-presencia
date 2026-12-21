package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.ports.TokenGenerator;
import software.ulpgc.presence.infrastructure.adapters.SecureRandomTokenGenerator;

import static org.assertj.core.api.Assertions.assertThat;

class SecureRandomTokenGeneratorTest {
    private final TokenGenerator generator = new SecureRandomTokenGenerator();

    @Test
    void generatesLongTokensThatFitInAnAddress() {
        assertThat(generator.generate()).matches("[A-Za-z0-9_-]{43}");
    }

    @Test
    void generatesADifferentTokenEachTime() {
        assertThat(generator.generate()).isNotEqualTo(generator.generate());
    }
}
