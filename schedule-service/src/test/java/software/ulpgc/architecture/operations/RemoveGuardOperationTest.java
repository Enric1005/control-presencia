package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.operations.RemoveGuardOperation;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RemoveGuardOperationTest {
    private static final Instant start = Instant.parse("2027-05-01T08:00:00Z");
    private final GuardStore guards = new InMemoryGuardStore();

    @BeforeEach
    void addGuard() {
        guards.add(new SavedGuard("may", new Guard("ana", start, start.plusSeconds(3600))));
    }

    @Test
    void removesAGuardThatHasNotStarted() {
        assertThat(remove("may", start.minusSeconds(1), "MANAGER")).isEqualTo(Operation.Output.noContent());
        assertThat(guards.findAll()).isEmpty();
    }

    @Test
    void keepsAGuardThatHasStarted() {
        assertRejected(remove("may", start, "MANAGER"), Operation.Output.conflict(RemoveGuardOperation.startedReason));
        assertRejected(remove("may", start.plusSeconds(9999), "MANAGER"), Operation.Output.conflict(RemoveGuardOperation.startedReason));
    }

    @Test
    void rejectsAnEmployeeOrAnUnknownGuard() {
        assertRejected(remove("may", start.minusSeconds(1), "EMPLOYEE"), Operation.Output.forbidden(RemoveGuardOperation.managerReason));
        assertRejected(remove("missing", start.minusSeconds(1), "MANAGER"), Operation.Output.notFound(RemoveGuardOperation.notFoundReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(guards.findAll()).hasSize(1);
    }

    private Operation.Output remove(String id, Instant now, String role) {
        return new RemoveGuardOperation(guards, () -> now)
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of("X-Role", role)));
    }
}
