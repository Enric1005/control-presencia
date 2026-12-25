package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.AssignmentRequest;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AssignScheduleOperationTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private static final LocalDate mayLast = LocalDate.of(2027, 5, 31);
    private final ScheduleStore schedules = new InMemoryScheduleStore();
    private final AssignmentStore assignments = new InMemoryAssignmentStore();

    @BeforeEach
    void addSchedule() {
        schedules.add(new SavedSchedule("office", "Oficina", "{}"));
    }

    @Test
    void assignsAScheduleToAnEmployee() {
        assertThat(assign(forEmployee("ana", mayFirst, Optional.empty()))).isEqualTo(Operation.Output.created("new"));
        assertThat(assignments.findAll()).containsExactly(
                new SavedAssignment("new", Assignment.forEmployee("office", "ana", mayFirst, Optional.empty())));
    }

    @Test
    void assignsAScheduleToATeam() {
        assertThat(assign(forTeam("bar"))).isEqualTo(Operation.Output.created("new"));
        assertThat(assignments.findAll()).containsExactly(
                new SavedAssignment("new", Assignment.forTeam("office", "bar", mayFirst, Optional.empty())));
    }

    @Test
    void twoAssignmentsOfTheSameEmployeeCannotOverlap() {
        assignments.add(new SavedAssignment("may", Assignment.forEmployee("office", "ana", mayFirst, Optional.of(mayLast))));

        assertThat(assign(forEmployee("ana", mayLast, Optional.empty())))
                .isEqualTo(Operation.Output.conflict(AssignScheduleOperation.overlapReason));
        assertThat(assign(forEmployee("ana", mayLast.plusDays(1), Optional.empty()))).isEqualTo(Operation.Output.created("new"));
    }

    @Test
    void anEmployeeAndATeamCanHaveScheduleOnTheSameDays() {
        assignments.add(new SavedAssignment("team", Assignment.forTeam("office", "bar", mayFirst, Optional.empty())));
        assignments.add(new SavedAssignment("other", Assignment.forEmployee("office", "luis", mayFirst, Optional.empty())));

        assertThat(assign(forEmployee("ana", mayFirst, Optional.empty()))).isEqualTo(Operation.Output.created("new"));
    }

    @Test
    void anEmployeeCannotAssignSchedules() {
        assertRejected(assign(Optional.of(forEmployee("ana", mayFirst, Optional.empty())), "EMPLOYEE"),
                Operation.Output.forbidden(AssignScheduleOperation.managerReason));
    }

    @Test
    void rejectsMissingOrContradictoryData() {
        assertRejected(assign(Optional.empty(), "MANAGER"), Operation.Output.badRequest(AssignScheduleOperation.missingReason));
        assertRejected(assign(new AssignmentRequest("office", Optional.of("ana"), Optional.of("bar"), mayFirst, Optional.empty())),
                Operation.Output.badRequest(AssignScheduleOperation.targetReason));
        assertRejected(assign(forEmployee("ana", mayFirst, Optional.of(mayFirst.minusDays(1)))),
                Operation.Output.badRequest(Assignment.endBeforeStartReason));
    }

    @Test
    void rejectsAnUnknownScheduleEmployeeOrTeam() {
        assertRejected(assign(new AssignmentRequest("missing", Optional.of("ana"), Optional.empty(), mayFirst, Optional.empty())),
                Operation.Output.notFound(AssignScheduleOperation.scheduleReason));
        assertRejected(assign(forEmployee("missing", mayFirst, Optional.empty())),
                Operation.Output.notFound(AssignScheduleOperation.employeeReason));
        assertRejected(assign(forTeam("missing")), Operation.Output.notFound(AssignScheduleOperation.teamReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(assignments.findAll()).isEmpty();
    }

    private static AssignmentRequest forEmployee(String employeeId, LocalDate from, Optional<LocalDate> to) {
        return new AssignmentRequest("office", Optional.of(employeeId), Optional.empty(), from, to);
    }

    private static AssignmentRequest forTeam(String teamId) {
        return new AssignmentRequest("office", Optional.empty(), Optional.of(teamId), mayFirst, Optional.empty());
    }

    private Operation.Output assign(AssignmentRequest request) {
        return assign(Optional.of(request), "MANAGER");
    }

    private Operation.Output assign(Optional<AssignmentRequest> request, String role) {
        return new AssignScheduleOperation(body -> request, schedules, new FakeEmployeeDirectory("ana", "bar"), assignments,
                () -> "new", new FakeAssignmentSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
