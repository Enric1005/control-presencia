package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.ManualPunchRequest;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.ports.ManualPunchDeserializer;

import java.util.Optional;

public class JsonManualPunchDeserializer implements ManualPunchDeserializer {

    @Override
    public Optional<ManualPunchRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private ManualPunchRequest requestIn(JsonObject json) {
        return new ManualPunchRequest(json.get("employeeId").getAsString(),
                PunchType.valueOf(json.get("type").getAsString()),
                JsonPunchFields.instantIn(json), JsonPunchFields.reasonIn(json));
    }
}
