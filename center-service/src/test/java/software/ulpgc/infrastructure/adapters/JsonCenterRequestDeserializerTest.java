package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.CenterRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonCenterRequestDeserializer;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonCenterRequestDeserializerTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private final JsonCenterRequestDeserializer deserializer = new JsonCenterRequestDeserializer();

    @Test
    void readsACenterAndRemovesTheSpacesAroundItsName() {
        assertThat(deserializer.deserialize("{\"name\":\" Oficina \",\"timeZone\":\"Atlantic/Canary\",\"closingTime\":\"16:00\"}"))
                .contains(new CenterRequest("Oficina", canary, Optional.of(LocalTime.of(16, 0))));
    }

    @Test
    void theClosingTimeIsOptional() {
        CenterRequest hospital = new CenterRequest("Hospital", canary, Optional.empty());

        assertThat(deserializer.deserialize("{\"name\":\"Hospital\",\"timeZone\":\"Atlantic/Canary\"}")).contains(hospital);
        assertThat(deserializer.deserialize("{\"name\":\"Hospital\",\"timeZone\":\"Atlantic/Canary\",\"closingTime\":null}")).contains(hospital);
    }

    @Test
    void anUnknownTimeZoneOrTimeIsEmpty() {
        assertThat(deserializer.deserialize("{\"name\":\"Oficina\",\"timeZone\":\"Canarias\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"name\":\"Oficina\",\"timeZone\":\"Atlantic/Canary\",\"closingTime\":\"25:00\"}")).isEmpty();
    }

    @Test
    void missingDataOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{\"timeZone\":\"Atlantic/Canary\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"name\":\"Oficina\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
        assertThat(deserializer.deserialize("")).isEmpty();
    }
}
