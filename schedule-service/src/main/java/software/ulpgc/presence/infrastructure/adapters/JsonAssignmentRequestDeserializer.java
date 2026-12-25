package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.assignment.AssignmentRequest;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.AssignmentRequestDeserializer;

import java.time.LocalDate;
import java.util.Optional;

public class JsonAssignmentRequestDeserializer implements AssignmentRequestDeserializer {

    @Override
    public Optional<AssignmentRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private AssignmentRequest requestIn(JsonObject json) {
        return new AssignmentRequest(json.get("scheduleId").getAsString(), textIn(json, "employeeId"), textIn(json, "teamId"),
                dateOf(json.get("from").getAsString()), textIn(json, "to").map(this::dateOf));
    }

    private Optional<String> textIn(JsonObject json, String field) {
        return Optional.ofNullable(json.get(field)).filter(value -> !value.isJsonNull()).map(JsonElement::getAsString);
    }

    private LocalDate dateOf(String text) {
        return RequestedDate.in(text).orElseThrow();
    }
}
