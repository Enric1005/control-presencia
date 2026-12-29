package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.RepeatedTest;
import software.ulpgc.presence.infrastructure.adapters.SixDigitCodeGenerator;

import static org.assertj.core.api.Assertions.assertThat;

class SixDigitCodeGeneratorTest {

    @RepeatedTest(100)
    void theCodeAlwaysHasSixDigits() {
        assertThat(new SixDigitCodeGenerator().generate()).matches("[0-9]{6}");
    }
}
