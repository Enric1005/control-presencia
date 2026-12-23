package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.CenterRequest;
import software.ulpgc.presence.architecture.ports.CenterRequestDeserializer;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

public class JsonCenterRequestDeserializer implements CenterRequestDeserializer {

    @Override
    public Optional<CenterRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private CenterRequest requestIn(JsonObject json) {
        return new CenterRequest(
                json.get("name").getAsString().strip(),
                ZoneId.of(json.get("timeZone").getAsString()),
                closingTimeIn(json));
    }

    private Optional<LocalTime> closingTimeIn(JsonObject json) {
        return Optional.ofNullable(json.get("closingTime"))
                .filter(time -> !time.isJsonNull())
                .map(JsonElement::getAsString)
                .map(LocalTime::parse);
    }
}
