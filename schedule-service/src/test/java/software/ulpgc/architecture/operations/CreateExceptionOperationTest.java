package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.ExceptionRequest;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.operations.CreateExceptionOperation;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateExceptionOperationTest {
    private static final LocalDate first = LocalDate.of(2027, 8, 1);
    private static final LocalDate last = LocalDate.of(2027, 8, 15);
    private static final TimeSlot morning = new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0));
    private final ExceptionStore exceptions = new InMemoryExceptionStore();

    @Test
    void aManagerGivesDaysOffOrOtherHours() {
        assertThat(create(request("ana", first, last, "Vacaciones"))).isEqualTo(Operation.Output.created("new"));
        assertThat(create(new ExceptionRequest("ana", last.plusDays(1), last.plusDays(1), "Turno", List.of(morning))))
                .isEqualTo(Operation.Output.created("new"));
        assertThat(exceptions.findAll()).extracting(SavedException::exception).containsExactly(
                new ScheduleException("ana", first, last, "Vacaciones", List.of()),
                new ScheduleException("ana", last.plusDays(1), last.plusDays(1), "Turno", List.of(morning)));
    }

    @Test
    void twoOfTheSameEmployeeCannotShareADay() {
        exceptions.add(new SavedException("first", new ScheduleException("ana", first, last, "Vacaciones", List.of())));

        assertThat(create(request("ana", last, last, "Viaje"))).isEqualTo(Operation.Output.conflict(CreateExceptionOperation.overlapReason));
        assertThat(create(request("ana", last.plusDays(1), last.plusDays(1), "Viaje"))).isEqualTo(Operation.Output.created("new"));
    }

    @Test
    void rejectsAnEmployeeAskingMissingDataOrAnUnknownEmployee() {
        assertRejected(create(Optional.of(request("ana", first, last, "Viaje")), "EMPLOYEE"),
                Operation.Output.forbidden(CreateExceptionOperation.managerReason));
        assertRejected(create(Optional.empty(), "MANAGER"), Operation.Output.badRequest(CreateExceptionOperation.missingReason));
        assertRejected(create(request("missing", first, last, "Viaje")), Operation.Output.notFound(CreateExceptionOperation.employeeReason));
    }

    @Test
    void rejectsAWrongReasonDatesOrHours() {
        assertRejected(create(request("ana", first, last, " ")), Operation.Output.badRequest(CreateExceptionOperation.reasonReason));
        assertRejected(create(request("ana", last, first, "Viaje")), Operation.Output.badRequest(ScheduleException.endBeforeStartReason));
        assertRejected(create(new ExceptionRequest("ana", first, last, "Turno", List.of(morning, morning))),
                Operation.Output.badRequest(CreateExceptionOperation.slotsReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(exceptions.findAll()).isEmpty();
    }

    private static ExceptionRequest request(String employeeId, LocalDate from, LocalDate to, String reason) {
        return new ExceptionRequest(employeeId, from, to, reason, List.of());
    }

    private Operation.Output create(ExceptionRequest request) {
        return create(Optional.of(request), "MANAGER");
    }

    private Operation.Output create(Optional<ExceptionRequest> request, String role) {
        return new CreateExceptionOperation(body -> request, new FakeEmployeeDirectory("ana", "bar"), exceptions, () -> "new", new FakeExceptionSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
