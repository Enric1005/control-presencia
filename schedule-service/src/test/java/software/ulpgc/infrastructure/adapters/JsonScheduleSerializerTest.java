package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleSerializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonScheduleSerializerTest {
    private static final SavedSchedule schedule = new SavedSchedule("1", "Oficina", "{\"cycle\":[null]}");
    private static final String json = "{\"id\":\"1\",\"name\":\"Oficina\",\"schedule\":{\"cycle\":[null]}}";
    private final JsonScheduleSerializer serializer = new JsonScheduleSerializer();

    @Test
    void writesOneAndAList() {
        assertThat(serializer.serialize(schedule)).isEqualTo(json);
        assertThat(serializer.serialize(List.of(schedule, schedule))).isEqualTo("[" + json + "," + json + "]");
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
