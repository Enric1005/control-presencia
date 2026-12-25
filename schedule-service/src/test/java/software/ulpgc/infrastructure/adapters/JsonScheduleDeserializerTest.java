package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonScheduleDeserializerTest {
    private final JsonScheduleDeserializer deserializer = new JsonScheduleDeserializer();

    @Test
    void readsTheThreeTypes() {
        assertThat(deserializer.deserialize(ScheduleExamples.officeData)).contains(ScheduleExamples.office);
        assertThat(deserializer.deserialize(ScheduleExamples.restaurantData)).contains(ScheduleExamples.restaurant);
        assertThat(deserializer.deserialize(ScheduleExamples.hospitalData)).contains(ScheduleExamples.hospital);
    }

    @Test
    void anUnknownOrMissingTypeIsEmpty() {
        assertInvalid(ScheduleExamples.officeData.replace("CONTINUOUS", "OTHER"));
        assertInvalid(ScheduleExamples.officeData.replace("\"type\"", "\"kind\""));
    }

    @Test
    void wrongDaysOrHoursAreEmpty() {
        assertInvalid(ScheduleExamples.officeData.replace("MONDAY", "LUNES"));
        assertInvalid(ScheduleExamples.officeData.replaceAll("\\[.*]", "[]"));
        assertInvalid(ScheduleExamples.officeData.replace("15:00", "25:00"));
        assertInvalid(ScheduleExamples.officeData.replace("\"end\"", "\"finish\""));
    }

    @Test
    void slotsThatOverlapOrAnEmptyCycleAreEmpty() {
        assertInvalid(ScheduleExamples.restaurantData.replace("20:00", "15:00"));
        assertInvalid(ScheduleExamples.hospitalData.replaceAll("\\[.*]", "[]"));
    }

    @Test
    void brokenJsonIsEmpty() {
        assertInvalid("{");
        assertInvalid("[]");
    }

    private void assertInvalid(String data) {
        assertThat(deserializer.deserialize(data)).isEmpty();
    }
}
