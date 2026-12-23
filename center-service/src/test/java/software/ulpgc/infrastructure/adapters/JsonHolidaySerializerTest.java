package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.infrastructure.adapters.JsonHolidaySerializer;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonHolidaySerializerTest {
    private static final Holiday holiday = new Holiday(LocalDate.of(2027, 5, 3), "Fiesta local");
    private static final String json = "{\"date\":\"2027-05-03\",\"name\":\"Fiesta local\"}";
    private final JsonHolidaySerializer serializer = new JsonHolidaySerializer();

    @Test
    void writesAHolidayAndAList() {
        assertThat(serializer.serialize(holiday)).isEqualTo(json);
        assertThat(serializer.serialize(List.of(holiday, holiday))).isEqualTo("[" + json + "," + json + "]");
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
