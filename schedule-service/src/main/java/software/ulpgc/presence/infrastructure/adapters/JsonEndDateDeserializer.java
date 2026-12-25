package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.EndDateDeserializer;

import java.time.LocalDate;
import java.util.Optional;

public class JsonEndDateDeserializer implements EndDateDeserializer {

    @Override
    public Optional<LocalDate> deserialize(String body) {
        try {
            return RequestedDate.in(JsonParser.parseString(body).getAsJsonObject().get("to").getAsString());
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }
}
