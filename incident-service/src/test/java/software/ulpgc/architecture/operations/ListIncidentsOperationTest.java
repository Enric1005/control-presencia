package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.operations.ListIncidentsOperation;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.day;
import static software.ulpgc.architecture.operations.IncidentExamples.incident;
import static software.ulpgc.architecture.operations.IncidentExamples.justifiedIncident;

class ListIncidentsOperationTest {
    private final IncidentStore store = new InMemoryIncidentStore();

    @BeforeEach
    void addIncidents() {
        store.add(justifiedIncident());
        store.add(incident("incident-2", "employee-2", day, IncidentType.LATE_ENTRY));
        store.add(incident("incident-3", "employee-1", day.plusDays(1), IncidentType.ABSENCE));
    }

    @Test
    void aManagerSeesEverythingWithoutFilters() {
        assertThat(list("MANAGER", Map.of())).isEqualTo(Operation.Output.ok("incident-1,incident-2,incident-3"));
    }

    @Test
    void theFiltersCanBeCombined() {
        assertThat(list("MANAGER", Map.of("status", "PENDING_REVIEW"))).isEqualTo(Operation.Output.ok("incident-1"));
        assertThat(list("MANAGER", Map.of("type", "LATE_ENTRY", "employeeId", "employee-2"))).isEqualTo(Operation.Output.ok("incident-2"));
        assertThat(list("MANAGER", Map.of("from", "2027-05-04"))).isEqualTo(Operation.Output.ok("incident-3"));
        assertThat(list("MANAGER", Map.of("from", "2027-05-03", "to", "2027-05-03"))).isEqualTo(Operation.Output.ok("incident-1,incident-2"));
    }

    @Test
    void anEmployeeOnlySeesTheirOwn() {
        assertThat(list("EMPLOYEE", Map.of("employeeId", "employee-1"))).isEqualTo(Operation.Output.ok("incident-1,incident-3"));
        assertThat(list("EMPLOYEE", Map.of("employeeId", "employee-2"))).isEqualTo(Operation.Output.forbidden(ListIncidentsOperation.forbiddenReason));
        assertThat(list("EMPLOYEE", Map.of())).isEqualTo(Operation.Output.forbidden(ListIncidentsOperation.forbiddenReason));
    }

    @Test
    void aWrongFilterIsRejected() {
        assertThat(list("MANAGER", Map.of("status", "HOLA"))).isEqualTo(Operation.Output.badRequest(ListIncidentsOperation.filterReason));
    }

    private Operation.Output list(String role, Map<String, String> filters) {
        return new ListIncidentsOperation(store, new FakeIncidentSerializer())
                .execute(new FakeInput("", Map.of(), filters, Map.of("X-Role", role, "X-Employee-Id", "employee-1")));
    }
}
