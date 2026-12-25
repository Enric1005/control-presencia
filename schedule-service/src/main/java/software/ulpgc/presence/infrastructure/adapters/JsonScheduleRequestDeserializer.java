package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.schedule.ScheduleRequest;
import software.ulpgc.presence.architecture.ports.ScheduleRequestDeserializer;

import java.util.Optional;

public class JsonScheduleRequestDeserializer implements ScheduleRequestDeserializer {

    @Override
    public Optional<ScheduleRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private ScheduleRequest requestIn(JsonObject json) {
        return new ScheduleRequest(json.get("name").getAsString().strip(), json.get("schedule").getAsJsonObject().toString());
    }
}
