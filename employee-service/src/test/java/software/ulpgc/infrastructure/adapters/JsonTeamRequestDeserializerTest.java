package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.TeamRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamRequestDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonTeamRequestDeserializerTest {
    private final JsonTeamRequestDeserializer deserializer = new JsonTeamRequestDeserializer();

    @Test
    void readsATeam() {
        assertThat(deserializer.deserialize("{\"name\":\" Cocina \"}")).contains(new TeamRequest("Cocina"));
    }

    @Test
    void aMissingNameOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{}")).isEmpty();
        assertThat(deserializer.deserialize("{\"name\":null}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
