package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.ScheduleRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleRequestDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonScheduleRequestDeserializerTest {
    private final JsonScheduleRequestDeserializer deserializer = new JsonScheduleRequestDeserializer();

    @Test
    void readsTheNameAndKeepsTheScheduleAsText() {
        assertThat(deserializer.deserialize("{\"name\":\" Oficina \",\"schedule\":{\"type\":\"ROTATING\",\"cycle\":[null]}}"))
                .contains(new ScheduleRequest("Oficina", "{\"type\":\"ROTATING\",\"cycle\":[null]}"));
    }

    @Test
    void missingDataOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{\"name\":\"Oficina\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"schedule\":{}}")).isEmpty();
        assertThat(deserializer.deserialize("{\"name\":\"Oficina\",\"schedule\":\"texto\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
