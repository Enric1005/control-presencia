package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.operations.ListGuardsOperation;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ListGuardsOperationTest {
    private static final Instant start = Instant.parse("2027-05-01T08:00:00Z");
    private final GuardStore guards = new InMemoryGuardStore();

    @BeforeEach
    void addGuards() {
        guards.add(new SavedGuard("ana-1", guardOf("ana")));
        guards.add(new SavedGuard("luis-1", guardOf("luis")));
    }

    @Test
    void aManagerSeesAllOrThoseOfAnEmployee() {
        assertThat(list(Map.of(), "MANAGER")).isEqualTo(Operation.Output.ok("ana-1,luis-1"));
        assertThat(list(Map.of("employeeId", "ana"), "MANAGER")).isEqualTo(Operation.Output.ok("ana-1"));
    }

    @Test
    void anEmployeeCannotSeeThem() {
        assertThat(list(Map.of(), "EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ListGuardsOperation.managerReason));
    }

    private static Guard guardOf(String employeeId) {
        return new Guard(employeeId, start, start.plusSeconds(3600));
    }

    private Operation.Output list(Map<String, String> queryParams, String role) {
        return new ListGuardsOperation(guards, new FakeGuardSerializer())
                .execute(new FakeInput("", Map.of(), queryParams, Map.of("X-Role", role)));
    }
}
