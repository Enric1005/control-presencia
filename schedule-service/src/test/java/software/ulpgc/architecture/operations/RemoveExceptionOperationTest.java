package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.operations.RemoveExceptionOperation;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RemoveExceptionOperationTest {
    private static final LocalDate first = LocalDate.of(2027, 8, 1);
    private static final Instant midnightInTheCanaries = Instant.parse("2027-07-31T23:00:00Z");
    private final CenterDirectory centers = new FakeCenterDirectory(Map.of("center-of-ana", ZoneId.of("Atlantic/Canary")), Set.of());
    private final ExceptionStore exceptions = new InMemoryExceptionStore();

    @BeforeEach
    void addException() {
        exceptions.add(new SavedException("august", new ScheduleException("ana", first, first.plusDays(5), "Vacaciones", List.of())));
    }

    @Test
    void removesItUntilTheDayBeforeInTheZoneOfTheCenter() {
        assertThat(remove("august", midnightInTheCanaries.minusSeconds(1), "MANAGER")).isEqualTo(Operation.Output.noContent());
        assertThat(exceptions.findAll()).isEmpty();
    }

    @Test
    void keepsItFromItsFirstDay() {
        assertRejected(remove("august", midnightInTheCanaries, "MANAGER"), Operation.Output.conflict(RemoveExceptionOperation.startedReason));
    }

    @Test
    void rejectsAnEmployeeOrAnUnknownException() {
        assertRejected(remove("august", Instant.EPOCH, "EMPLOYEE"), Operation.Output.forbidden(RemoveExceptionOperation.managerReason));
        assertRejected(remove("missing", Instant.EPOCH, "MANAGER"), Operation.Output.notFound(RemoveExceptionOperation.notFoundReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(exceptions.findAll()).hasSize(1);
    }

    private Operation.Output remove(String id, Instant now, String role) {
        return new RemoveExceptionOperation(exceptions, new FakeEmployeeDirectory("ana", "bar"), centers, () -> now)
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of("X-Role", role)));
    }
}
