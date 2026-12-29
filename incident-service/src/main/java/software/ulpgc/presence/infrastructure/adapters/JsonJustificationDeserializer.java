package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.ports.JustificationDeserializer;

import java.util.Optional;

public class JsonJustificationDeserializer implements JustificationDeserializer {

    @Override
    public Optional<String> deserialize(String body) {
        try {
            return JsonIncidentText.in(JsonParser.parseString(body).getAsJsonObject(), "text");
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }
}
