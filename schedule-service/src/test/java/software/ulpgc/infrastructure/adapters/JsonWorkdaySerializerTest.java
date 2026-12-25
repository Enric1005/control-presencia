package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.workday.EmployeeWorkday;
import software.ulpgc.presence.architecture.model.workday.Workday;
import software.ulpgc.presence.architecture.model.workday.WorkdaySlot;
import software.ulpgc.presence.infrastructure.adapters.JsonWorkdaySerializer;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonWorkdaySerializerTest {
    private static final LocalDate monday = LocalDate.of(2027, 3, 1);
    private static final WorkdaySlot slot = new WorkdaySlot(Instant.parse("2027-03-01T08:00:00Z"), Instant.parse("2027-03-01T15:00:00Z"),
            Instant.parse("2027-03-01T15:30:00Z"), Instant.parse("2027-03-01T16:00:00Z"));

    @Test
    void writesTheSlotsOfEachDay() {
        String json = new JsonWorkdaySerializer().serialize(List.of(
                new EmployeeWorkday("ana", new Workday(monday, List.of(slot))),
                new EmployeeWorkday("ana", new Workday(monday.plusDays(1), List.of()))));

        assertThat(json).isEqualTo("[{\"employeeId\":\"ana\",\"date\":\"2027-03-01\",\"slots\":[{\"startsAt\":\"2027-03-01T08:00:00Z\","
                + "\"endsAt\":\"2027-03-01T15:00:00Z\",\"exitAt\":\"2027-03-01T15:30:00Z\",\"closeAt\":\"2027-03-01T16:00:00Z\"}]},"
                + "{\"employeeId\":\"ana\",\"date\":\"2027-03-02\",\"slots\":[]}]");
    }
}
