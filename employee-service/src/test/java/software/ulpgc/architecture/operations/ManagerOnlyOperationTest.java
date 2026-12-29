package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.ManagerOnlyOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ManagerOnlyOperationTest {
    @Test
    void aManagerGetsTheAnswer() {
        assertThat(executeAs("MANAGER")).isEqualTo(Operation.Output.ok("teams"));
    }

    @Test
    void anEmployeeIsRejected() {
        assertThat(executeAs("EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ManagerOnlyOperation.managerReason));
    }

    private Operation.Output executeAs(String role) {
        return new ManagerOnlyOperation(input -> Operation.Output.ok("teams"))
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
