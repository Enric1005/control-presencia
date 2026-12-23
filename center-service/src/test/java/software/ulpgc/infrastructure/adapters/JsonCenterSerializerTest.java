package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.infrastructure.adapters.JsonCenterSerializer;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonCenterSerializerTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private static final Center office = new Center("1", "Oficina", canary, Optional.of(LocalTime.of(16, 0)));
    private static final Center hospital = new Center("2", "Hospital", canary, Optional.empty());
    private static final String officeJson = "{\"id\":\"1\",\"name\":\"Oficina\",\"timeZone\":\"Atlantic/Canary\",\"closingTime\":\"16:00\"}";
    private static final String hospitalJson = "{\"id\":\"2\",\"name\":\"Hospital\",\"timeZone\":\"Atlantic/Canary\",\"closingTime\":null}";
    private final JsonCenterSerializer serializer = new JsonCenterSerializer();

    @Test
    void writesACenter() {
        assertThat(serializer.serialize(office)).isEqualTo(officeJson);
    }

    @Test
    void aCenterThatNeverClosesHasNoClosingTime() {
        assertThat(serializer.serialize(hospital)).isEqualTo(hospitalJson);
    }

    @Test
    void writesAListOfCenters() {
        assertThat(serializer.serialize(List.of(office, hospital))).isEqualTo("[" + officeJson + "," + hospitalJson + "]");
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
