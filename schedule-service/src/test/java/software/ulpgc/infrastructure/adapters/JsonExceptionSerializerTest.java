package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.infrastructure.adapters.JsonExceptionSerializer;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonExceptionSerializerTest {
    private static final LocalDate first = LocalDate.of(2027, 8, 1);
    private static final TimeSlot morning = new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0));
    private final JsonExceptionSerializer serializer = new JsonExceptionSerializer();

    @Test
    void writesOneAndAList() {
        String dayOff = "{\"id\":\"1\",\"employeeId\":\"ana\",\"from\":\"2027-08-01\",\"to\":\"2027-08-01\",\"reason\":\"Viaje\",\"slots\":[]}";
        String change = dayOff.replace("[]", "[{\"start\":\"08:00\",\"end\":\"15:00\"}]");

        assertThat(serializer.serialize(saved(List.of()))).isEqualTo(dayOff);
        assertThat(serializer.serialize(List.of(saved(List.of()), saved(List.of(morning))))).isEqualTo("[" + dayOff + "," + change + "]");
    }

    private static SavedException saved(List<TimeSlot> slots) {
        return new SavedException("1", new ScheduleException("ana", first, first, "Viaje", slots));
    }
}
