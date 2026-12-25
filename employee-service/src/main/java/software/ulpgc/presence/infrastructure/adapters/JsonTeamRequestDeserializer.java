package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.TeamRequest;
import software.ulpgc.presence.architecture.ports.TeamRequestDeserializer;

import java.util.Optional;

public class JsonTeamRequestDeserializer implements TeamRequestDeserializer {

    @Override
    public Optional<TeamRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private TeamRequest requestIn(JsonObject json) {
        return new TeamRequest(json.get("name").getAsString().strip());
    }
}
