package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.operations.EndAssignmentOperation;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class EndAssignmentOperationTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private static final LocalDate mayLast = LocalDate.of(2027, 5, 31);
    private final AssignmentStore assignments = new InMemoryAssignmentStore();

    @BeforeEach
    void addAssignment() {
        assignments.add(new SavedAssignment("may", Assignment.forEmployee("office", "ana", mayFirst, Optional.of(mayLast))));
    }

    @Test
    void setsTheLastDay() {
        assertThat(end("may", Optional.of(mayFirst), "MANAGER")).isEqualTo(Operation.Output.noContent());
        assertThat(lastDay()).contains(mayFirst);
    }

    @Test
    void theLastDayMustBeInsideTheAssignment() {
        assertRejected(end("may", Optional.of(mayFirst.minusDays(1)), "MANAGER"), Operation.Output.badRequest(EndAssignmentOperation.periodReason));
        assertRejected(end("may", Optional.of(mayLast.plusDays(1)), "MANAGER"), Operation.Output.badRequest(EndAssignmentOperation.periodReason));
    }

    @Test
    void rejectsAnEmployeeAnUnknownAssignmentOrAMissingDate() {
        assertRejected(end("may", Optional.of(mayFirst), "EMPLOYEE"), Operation.Output.forbidden(EndAssignmentOperation.managerReason));
        assertRejected(end("missing", Optional.of(mayFirst), "MANAGER"), Operation.Output.notFound(EndAssignmentOperation.notFoundReason));
        assertRejected(end("may", Optional.empty(), "MANAGER"), Operation.Output.badRequest(EndAssignmentOperation.dateReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(lastDay()).contains(mayLast);
    }

    private Optional<LocalDate> lastDay() {
        return assignments.find("may").orElseThrow().assignment().to();
    }

    private Operation.Output end(String id, Optional<LocalDate> lastDay, String role) {
        return new EndAssignmentOperation(body -> lastDay, assignments)
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of("X-Role", role)));
    }
}
