package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.FakeInput;
import software.ulpgc.presence.architecture.operations.support.Caller;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CallerTest {

    @Test
    void onlyTheManagerRoleIsAManager() {
        assertThat(callerWith(Map.of("X-Role", "MANAGER")).isManager()).isTrue();
        assertThat(callerWith(Map.of("X-Role", "EMPLOYEE")).isManager()).isFalse();
    }

    @Test
    void aCallerWithoutRoleIsNotAManager() {
        assertThat(callerWith(Map.of()).isManager()).isFalse();
    }

    private Caller callerWith(Map<String, String> headers) {
        return Caller.of(new FakeInput("", Map.of(), Map.of(), headers));
    }
}
