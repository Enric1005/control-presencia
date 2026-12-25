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
        assertThat(callerWith(Map.of()).isManager()).isFalse();
    }

    @Test
    void aManagerSeesEveryoneAndAnEmployeeOnlyThemselves() {
        Caller employee = callerWith(Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "employee-1"));

        assertThat(callerWith(Map.of("X-Role", "MANAGER")).canSee("employee-1")).isTrue();
        assertThat(employee.canSee("employee-1")).isTrue();
        assertThat(employee.canSee("employee-2")).isFalse();
        assertThat(callerWith(Map.of()).canSee("employee-1")).isFalse();
    }

    private Caller callerWith(Map<String, String> headers) {
        return Caller.of(new FakeInput("", Map.of(), Map.of(), headers));
    }
}
