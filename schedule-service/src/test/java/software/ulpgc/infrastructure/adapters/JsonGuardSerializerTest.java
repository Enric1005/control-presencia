package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.infrastructure.adapters.JsonGuardSerializer;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonGuardSerializerTest {
    private static final SavedGuard guard = new SavedGuard("1",
            new Guard("ana", Instant.parse("2027-05-01T08:00:00Z"), Instant.parse("2027-05-02T08:00:00Z")));
    private static final String json =
            "{\"id\":\"1\",\"employeeId\":\"ana\",\"startsAt\":\"2027-05-01T08:00:00Z\",\"endsAt\":\"2027-05-02T08:00:00Z\"}";
    private final JsonGuardSerializer serializer = new JsonGuardSerializer();

    @Test
    void writesOneAndAList() {
        assertThat(serializer.serialize(guard)).isEqualTo(json);
        assertThat(serializer.serialize(List.of(guard, guard))).isEqualTo("[" + json + "," + json + "]");
    }
}
