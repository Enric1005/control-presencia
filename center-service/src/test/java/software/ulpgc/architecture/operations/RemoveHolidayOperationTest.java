package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.operations.AddHolidayOperation;
import software.ulpgc.presence.architecture.operations.RemoveHolidayOperation;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RemoveHolidayOperationTest {
    private static final LocalDate today = LocalDate.of(2027, 5, 3);
    private final CenterStore centers = new InMemoryCenterStore();
    private final HolidayStore holidays = new InMemoryHolidayStore();

    @BeforeEach
    void addCenter() {
        centers.add(new Center("office", "Oficina", ZoneId.of("Atlantic/Canary"), Optional.empty()));
    }

    @Test
    void aManagerRemovesTheHolidayOfToday() {
        holidays.add("office", new Holiday(today, "Fiesta local"));

        assertThat(remove("office", "2027-05-03", "MANAGER")).isEqualTo(Operation.Output.noContent());
        assertThat(holidays.findByYear("office", 2027)).isEmpty();
    }

    @Test
    void theHolidayOfYesterdayStays() {
        holidays.add("office", new Holiday(today.minusDays(1), "Ayer"));

        assertThat(remove("office", "2027-05-02", "MANAGER")).isEqualTo(Operation.Output.badRequest(AddHolidayOperation.pastReason));
        assertThat(holidays.findByYear("office", 2027)).hasSize(1);
    }

    @Test
    void anEmployeeCannotRemoveHolidays() {
        holidays.add("office", new Holiday(today, "Fiesta local"));

        assertThat(remove("office", "2027-05-03", "EMPLOYEE")).isEqualTo(Operation.Output.forbidden(AddHolidayOperation.managerReason));
        assertThat(holidays.findByYear("office", 2027)).hasSize(1);
    }

    @Test
    void rejectsAnUnknownCenterOrAWrongDate() {
        assertThat(remove("missing", "2027-05-03", "MANAGER")).isEqualTo(Operation.Output.notFound(AddHolidayOperation.notFoundReason));
        assertThat(remove("office", "2027-02-30", "MANAGER")).isEqualTo(Operation.Output.badRequest(RemoveHolidayOperation.dateReason));
    }

    private Operation.Output remove(String centerId, String date, String role) {
        return new RemoveHolidayOperation(centers, holidays, () -> Instant.parse("2027-05-03T10:00:00Z"))
                .execute(new FakeInput("", Map.of("id", centerId, "date", date), Map.of(), Map.of("X-Role", role)));
    }
}
