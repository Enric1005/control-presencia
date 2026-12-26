package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.FakeInput;
import software.ulpgc.presence.architecture.operations.support.Caller;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CallerTest {
    @Test
    void readsTheEmployeeFromTheHeader() {
        FakeInput input = new FakeInput("", Map.of(), Map.of(), Map.of("X-Employee-Id", "ana"));
        assertThat(Caller.of(input).employeeId()).contains("ana");
    }

    @Test
    void anAccountWithoutEmployeeHasNone() {
        assertThat(Caller.of(FakeInput.empty()).employeeId()).isEmpty();
    }
}
