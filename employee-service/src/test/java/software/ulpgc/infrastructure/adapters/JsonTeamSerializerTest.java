package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamSerializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonTeamSerializerTest {
    private static final Team team = new Team("1", "Cocina");
    private static final String json = "{\"id\":\"1\",\"name\":\"Cocina\"}";
    private final JsonTeamSerializer serializer = new JsonTeamSerializer();

    @Test
    void writesOneAndAList() {
        assertThat(serializer.serialize(team)).isEqualTo(json);
        assertThat(serializer.serialize(List.of(team, team))).isEqualTo("[" + json + "," + json + "]");
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
