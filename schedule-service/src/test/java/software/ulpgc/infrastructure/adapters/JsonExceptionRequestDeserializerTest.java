package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.ExceptionRequest;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.infrastructure.adapters.JsonExceptionRequestDeserializer;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonExceptionRequestDeserializerTest {
    private static final String dayOff = "{\"employeeId\":\"ana\",\"from\":\"2027-08-01\",\"to\":\"2027-08-01\",\"reason\":\" Viaje \"}";
    private static final LocalDate first = LocalDate.of(2027, 8, 1);
    private final JsonExceptionRequestDeserializer deserializer = new JsonExceptionRequestDeserializer();

    @Test
    void withoutSlotsItIsADayOff() {
        assertThat(deserializer.deserialize(dayOff)).contains(new ExceptionRequest("ana", first, first, "Viaje", List.of()));
    }

    @Test
    void readsTheNewSlots() {
        TimeSlot evening = new TimeSlot(LocalTime.of(20, 0), LocalTime.MIDNIGHT);
        assertThat(deserializer.deserialize(withSlots("[{\"start\":\"20:00\",\"end\":\"00:00\"}]")))
                .contains(new ExceptionRequest("ana", first, first, "Viaje", List.of(evening)));
    }

    @Test
    void missingDataWrongDatesOrHoursAreEmpty() {
        assertThat(deserializer.deserialize(dayOff.replace("reason", "why"))).isEmpty();
        assertThat(deserializer.deserialize(dayOff.replace("2027-08-01", "2027-02-30"))).isEmpty();
        assertThat(deserializer.deserialize(withSlots("[{\"start\":\"25:00\",\"end\":\"00:00\"}]"))).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }

    private static String withSlots(String slots) {
        return dayOff.replace("}", ",\"slots\":" + slots + "}");
    }
}
