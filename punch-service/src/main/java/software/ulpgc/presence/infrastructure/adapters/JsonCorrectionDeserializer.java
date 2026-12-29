package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.CorrectionRequest;
import software.ulpgc.presence.architecture.ports.CorrectionDeserializer;

import java.util.Optional;

public class JsonCorrectionDeserializer implements CorrectionDeserializer {

    @Override
    public Optional<CorrectionRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private CorrectionRequest requestIn(JsonObject json) {
        return new CorrectionRequest(JsonPunchFields.instantIn(json), JsonPunchFields.reasonIn(json));
    }
}
