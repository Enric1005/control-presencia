package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.CorrectionRequest;
import software.ulpgc.presence.architecture.model.ManualPunchRequest;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.infrastructure.adapters.JsonCorrectionDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonManualPunchDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonPunchTypeDeserializer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JsonPunchDeserializersTest {
    private static final Instant at = Instant.parse("2027-05-03T08:00:00Z");

    @Test
    void readsTheType() {
        JsonPunchTypeDeserializer deserializer = new JsonPunchTypeDeserializer();
        assertThat(deserializer.deserialize("{\"type\":\"IN\"}")).contains(PunchType.IN);
        assertThat(deserializer.deserialize("{\"type\":\"OUT\"}")).contains(PunchType.OUT);
        assertThat(deserializer.deserialize("{\"type\":\"LUNCH\"}")).isEmpty();
        assertThat(deserializer.deserialize("{}")).isEmpty();
        assertThat(deserializer.deserialize("")).isEmpty();
    }

    @Test
    void readsACorrection() {
        assertThat(correction("2027-05-03T08:00:00.9Z", " Se olvidó ")).isEqualTo(new CorrectionRequest(at, "Se olvidó"));
    }

    @Test
    void theReasonHasBetweenOneAndFiveHundredLetters() {
        assertThat(correction("2027-05-03T08:00:00Z", "a".repeat(500))).isNotNull();
        assertThat(correction("2027-05-03T08:00:00Z", "a".repeat(501))).isNull();
        assertThat(correction("2027-05-03T08:00:00Z", "  ")).isNull();
        assertThat(correction("ayer", "Se olvidó")).isNull();
        assertThat(correction("+10000-05-03T08:00:00Z", "Se olvidó")).isNull();
    }

    @Test
    void readsAManualPunch() {
        String json = "{\"employeeId\":\"ana\",\"type\":\"IN\",\"at\":\"2027-05-03T08:00:00Z\",\"reason\":\"Se olvidó\"}";
        JsonManualPunchDeserializer deserializer = new JsonManualPunchDeserializer();
        assertThat(deserializer.deserialize(json)).contains(new ManualPunchRequest("ana", PunchType.IN, at, "Se olvidó"));
        assertThat(deserializer.deserialize(json.replace("employeeId", "other"))).isEmpty();
    }

    private static CorrectionRequest correction(String at, String reason) {
        return new JsonCorrectionDeserializer()
                .deserialize("{\"at\":\"" + at + "\",\"reason\":\"" + reason + "\"}").orElse(null);
    }
}
