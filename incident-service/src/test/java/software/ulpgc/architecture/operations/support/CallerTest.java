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
    void knowsWhetherTheCallerIsAManagerAndWhichEmployee() {
        Caller manager = Caller.of(new FakeInput("", Map.of(), Map.of(),
                Map.of("X-Role", "MANAGER", "X-Account-Id", "account", "X-Employee-Id", "ana")));
        assertThat(manager.isManager()).isTrue();
        assertThat(manager.accountId()).contains("account");
        assertThat(manager.is("ana")).isTrue();
        assertThat(manager.is("luis")).isFalse();
        assertThat(Caller.of(FakeInput.empty()).isManager()).isFalse();
        assertThat(Caller.of(FakeInput.empty()).is("ana")).isFalse();
    }

    @Test
    void anEmployeeSeesOnlyTheirOwnAndAManagerSeesAll() {
        Caller employee = Caller.of(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "ana")));
        Caller manager = Caller.of(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", "MANAGER")));
        assertThat(employee.canSee("ana")).isTrue();
        assertThat(employee.canSee("luis")).isFalse();
        assertThat(manager.canSee("luis")).isTrue();
    }

    @Test
    void anAccountWithoutEmployeeHasNone() {
        assertThat(Caller.of(FakeInput.empty()).employeeId()).isEmpty();
    }
}
