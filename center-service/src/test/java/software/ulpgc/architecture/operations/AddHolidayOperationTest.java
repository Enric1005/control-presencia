package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.operations.AddHolidayOperation;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AddHolidayOperationTest {
    private static final LocalDate today = LocalDate.of(2027, 5, 3);
    private static final Holiday holiday = new Holiday(today, "Fiesta local");
    private final CenterStore centers = new InMemoryCenterStore();
    private final HolidayStore holidays = new InMemoryHolidayStore();

    @BeforeEach
    void addCenter() {
        centers.add(new Center("office", "Oficina", ZoneId.of("Atlantic/Canary"), Optional.empty()));
    }

    @Test
    void aManagerAddsAHolidayForToday() {
        assertThat(add("office", Optional.of(holiday), "MANAGER")).isEqualTo(Operation.Output.created("2027-05-03"));
        assertThat(holidays.findByYear("office", 2027)).containsExactly(holiday);
    }

    @Test
    void rejectsYesterday() {
        assertRejected(add("office", Optional.of(new Holiday(today.minusDays(1), "Ayer")), "MANAGER"),
                Operation.Output.badRequest(AddHolidayOperation.pastReason));
    }

    @Test
    void anEmployeeCannotAddHolidays() {
        assertRejected(add("office", Optional.of(holiday), "EMPLOYEE"), Operation.Output.forbidden(AddHolidayOperation.managerReason));
    }

    @Test
    void anUnknownCenterIsNotFound() {
        assertRejected(add("missing", Optional.of(holiday), "MANAGER"), Operation.Output.notFound(AddHolidayOperation.notFoundReason));
    }

    @Test
    void rejectsARequestThatIsNotUnderstoodOrHasAnInvalidName() {
        assertRejected(add("office", Optional.empty(), "MANAGER"), Operation.Output.badRequest(AddHolidayOperation.missingReason));
        assertRejected(add("office", Optional.of(new Holiday(today, " ")), "MANAGER"), Operation.Output.badRequest(AddHolidayOperation.nameReason));
    }

    @Test
    void aRepeatedDayKeepsTheFirstHoliday() {
        holidays.add("office", holiday);

        assertThat(add("office", Optional.of(new Holiday(today, "Otro")), "MANAGER"))
                .isEqualTo(Operation.Output.conflict(AddHolidayOperation.repeatedReason));
        assertThat(holidays.findByYear("office", 2027)).containsExactly(holiday);
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(holidays.findByYear("office", 2027)).isEmpty();
    }

    private Operation.Output add(String centerId, Optional<Holiday> request, String role) {
        return new AddHolidayOperation(body -> request, centers, holidays, () -> Instant.parse("2027-05-03T10:00:00Z"), new FakeHolidaySerializer())
                .execute(new FakeInput("", Map.of("id", centerId), Map.of(), Map.of("X-Role", role)));
    }
}
