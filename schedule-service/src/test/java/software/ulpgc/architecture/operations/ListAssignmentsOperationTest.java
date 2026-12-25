package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.operations.ListAssignmentsOperation;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ListAssignmentsOperationTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private final AssignmentStore assignments = new InMemoryAssignmentStore();

    @BeforeEach
    void addAssignments() {
        assignments.add(new SavedAssignment("ana-1", Assignment.forEmployee("office", "ana", mayFirst, Optional.empty())));
        assignments.add(new SavedAssignment("team-1", Assignment.forTeam("office", "bar", mayFirst, Optional.empty())));
    }

    @Test
    void aManagerSeesAllOrThoseOfAnEmployee() {
        assertThat(list(Map.of(), "MANAGER")).isEqualTo(Operation.Output.ok("ana-1,team-1"));
        assertThat(list(Map.of("employeeId", "ana"), "MANAGER")).isEqualTo(Operation.Output.ok("ana-1"));
    }

    @Test
    void anEmployeeCannotSeeThem() {
        assertThat(list(Map.of(), "EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ListAssignmentsOperation.managerReason));
    }

    private Operation.Output list(Map<String, String> queryParams, String role) {
        return new ListAssignmentsOperation(assignments, new FakeAssignmentSerializer())
                .execute(new FakeInput("", Map.of(), queryParams, Map.of("X-Role", role)));
    }
}
