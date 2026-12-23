package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.HolidayDeserializer;

import java.util.Optional;

public class JsonHolidayDeserializer implements HolidayDeserializer {

    @Override
    public Optional<Holiday> deserialize(String body) {
        try {
            return Optional.of(holidayIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private Holiday holidayIn(JsonObject json) {
        return new Holiday(RequestedDate.in(json.get("date").getAsString()).orElseThrow(), json.get("name").getAsString().strip());
    }
}
