package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.adapters.JsonEndDateDeserializer;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class JsonEndDateDeserializerTest {
    private final JsonEndDateDeserializer deserializer = new JsonEndDateDeserializer();

    @Test
    void readsTheLastDay() {
        assertThat(deserializer.deserialize("{\"to\":\"2027-05-31\"}")).contains(LocalDate.of(2027, 5, 31));
    }

    @Test
    void aMissingOrWrongDateIsEmpty() {
        assertThat(deserializer.deserialize("{}")).isEmpty();
        assertThat(deserializer.deserialize("{\"to\":\"2027-02-30\"}")).isEmpty();
        assertThat(deserializer.deserialize("")).isEmpty();
    }
}
