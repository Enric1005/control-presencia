package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.GuardRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonGuardRequestDeserializer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JsonGuardRequestDeserializerTest {
    private final JsonGuardRequestDeserializer deserializer = new JsonGuardRequestDeserializer();

    @Test
    void readsTheInstantsWithoutSeconds() {
        assertThat(deserializer.deserialize(guard("2027-05-01T08:00:59.5Z", "2027-05-02T09:00:00+01:00")))
                .contains(new GuardRequest("ana", Instant.parse("2027-05-01T08:00:00Z"), Instant.parse("2027-05-02T08:00:00Z")));
    }

    @Test
    void missingDataWrongTimesOrBrokenJsonAreEmpty() {
        assertThat(deserializer.deserialize("{\"employeeId\":\"ana\",\"startsAt\":\"2027-05-01T08:00:00Z\"}")).isEmpty();
        assertThat(deserializer.deserialize(guard("2027-05-01", "2027-05-02"))).isEmpty();
        assertThat(deserializer.deserialize(guard("+12027-05-01T08:00:00Z", "+12027-05-01T09:00:00Z"))).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }

    private static String guard(String startsAt, String endsAt) {
        return "{\"employeeId\":\"ana\",\"startsAt\":\"" + startsAt + "\",\"endsAt\":\"" + endsAt + "\"}";
    }
}
