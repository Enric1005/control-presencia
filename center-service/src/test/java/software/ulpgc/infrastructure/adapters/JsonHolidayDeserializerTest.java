package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.infrastructure.adapters.JsonHolidayDeserializer;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class JsonHolidayDeserializerTest {
    private final JsonHolidayDeserializer deserializer = new JsonHolidayDeserializer();

    @Test
    void readsAHoliday() {
        assertThat(deserializer.deserialize("{\"date\":\"2027-05-03\",\"name\":\" Fiesta local \"}"))
                .contains(new Holiday(LocalDate.of(2027, 5, 3), "Fiesta local"));
    }

    @Test
    void aWrongDateMissingDataOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{\"date\":\"2027-02-30\",\"name\":\"Fiesta\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"date\":\"2027-05-03\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"name\":\"Fiesta\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"date\":\"+12345-01-01\",\"name\":\"Fiesta\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
