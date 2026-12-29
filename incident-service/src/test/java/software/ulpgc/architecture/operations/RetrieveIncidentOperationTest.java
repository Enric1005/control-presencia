package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.RetrieveIncidentOperation;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;

class RetrieveIncidentOperationTest {
    private final IncidentStore store = new InMemoryIncidentStore();

    @Test
    void theEmployeeAndTheManagersSeeTheIncident() {
        store.add(openIncident());

        assertThat(retrieve("EMPLOYEE", "employee-1")).isEqualTo(Operation.Output.ok("incident-1:PENDING_JUSTIFICATION"));
        assertThat(retrieve("MANAGER", "employee-9")).isEqualTo(Operation.Output.ok("incident-1:PENDING_JUSTIFICATION"));
    }

    @Test
    void otherEmployeesDoNot() {
        store.add(openIncident());

        assertThat(retrieve("EMPLOYEE", "employee-2")).isEqualTo(Operation.Output.forbidden(RetrieveIncidentOperation.forbiddenReason));
    }

    @Test
    void anUnknownIncidentIsNotFound() {
        assertThat(retrieve("MANAGER", "employee-9")).isEqualTo(Operation.Output.notFound(RetrieveIncidentOperation.unknownReason));
    }

    private Operation.Output retrieve(String role, String employeeId) {
        return new RetrieveIncidentOperation(store, new FakeIncidentSerializer()).execute(new FakeInput(
                "", Map.of("id", "incident-1"), Map.of(), Map.of("X-Role", role, "X-Employee-Id", employeeId)));
    }
}
