package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.TeamChange;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.TeamChangeDeserializer;

import java.util.Optional;

public class JsonTeamChangeDeserializer implements TeamChangeDeserializer {

    @Override
    public Optional<TeamChange> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private TeamChange requestIn(JsonObject json) {
        return new TeamChange(teamIn(json), RequestedDate.in(json.get("from").getAsString()).orElseThrow());
    }

    private Optional<String> teamIn(JsonObject json) {
        return Optional.ofNullable(json.get("teamId")).map(JsonElement::getAsString);
    }
}
