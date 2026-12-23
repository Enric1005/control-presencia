package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.operations.AddHolidayOperation;
import software.ulpgc.presence.architecture.operations.ListHolidaysOperation;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ListHolidaysOperationTest {
    private final CenterStore centers = new InMemoryCenterStore();
    private final HolidayStore holidays = new InMemoryHolidayStore();

    @BeforeEach
    void addCenter() {
        centers.add(new Center("office", "Oficina", ZoneId.of("Atlantic/Canary"), Optional.empty()));
    }

    @Test
    void returnsTheHolidaysOfTheYear() {
        holidays.add("office", new Holiday(LocalDate.of(2026, 12, 31), "Fin de año"));
        holidays.add("office", new Holiday(LocalDate.of(2027, 1, 1), "Año Nuevo"));

        assertThat(list("office", Map.of("year", "2027"))).isEqualTo(Operation.Output.ok("2027-01-01"));
    }

    @Test
    void theYearIsRequired() {
        assertThat(list("office", Map.of())).isEqualTo(Operation.Output.badRequest(ListHolidaysOperation.yearReason));
        assertThat(list("office", Map.of("year", "27"))).isEqualTo(Operation.Output.badRequest(ListHolidaysOperation.yearReason));
    }

    @Test
    void anUnknownCenterIsNotFound() {
        assertThat(list("missing", Map.of("year", "2027"))).isEqualTo(Operation.Output.notFound(AddHolidayOperation.notFoundReason));
    }

    private Operation.Output list(String centerId, Map<String, String> queryParams) {
        return new ListHolidaysOperation(centers, holidays, new FakeHolidaySerializer())
                .execute(new FakeInput("", Map.of("id", centerId), queryParams, Map.of()));
    }
}
