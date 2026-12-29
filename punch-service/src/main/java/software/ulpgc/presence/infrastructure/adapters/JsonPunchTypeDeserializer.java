package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.ports.PunchTypeDeserializer;

import java.util.Optional;

public class JsonPunchTypeDeserializer implements PunchTypeDeserializer {

    @Override
    public Optional<PunchType> deserialize(String body) {
        try {
            return Optional.of(PunchType.valueOf(JsonParser.parseString(body).getAsJsonObject().get("type").getAsString()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }
}
