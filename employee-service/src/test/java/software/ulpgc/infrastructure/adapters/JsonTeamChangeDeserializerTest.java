package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.TeamChange;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamChangeDeserializer;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonTeamChangeDeserializerTest {
    private static final LocalDate firstOfJune = LocalDate.of(2027, 6, 1);
    private final JsonTeamChangeDeserializer deserializer = new JsonTeamChangeDeserializer();

    @Test
    void readsTheTeamAndTheDate() {
        assertThat(deserializer.deserialize("{\"teamId\":\"bar\",\"from\":\"2027-06-01\"}"))
                .contains(new TeamChange(Optional.of("bar"), firstOfJune));
    }

    @Test
    void theTeamCanBeMissing() {
        assertThat(deserializer.deserialize("{\"from\":\"2027-06-01\"}")).contains(new TeamChange(Optional.empty(), firstOfJune));
    }

    @Test
    void aMissingOrWrongDateOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{\"teamId\":\"bar\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"teamId\":\"bar\",\"from\":\"2027-02-30\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"teamId\":\"bar\",\"from\":\"mañana\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"teamId\":\"bar\",\"from\":\"+12345-06-01\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
