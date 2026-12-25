package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.exception.ExceptionRequest;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.ExceptionRequestDeserializer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class JsonExceptionRequestDeserializer implements ExceptionRequestDeserializer {

    @Override
    public Optional<ExceptionRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private ExceptionRequest requestIn(JsonObject json) {
        return new ExceptionRequest(json.get("employeeId").getAsString(), dateIn(json, "from"), dateIn(json, "to"),
                json.get("reason").getAsString().strip(), slotsIn(json));
    }

    private LocalDate dateIn(JsonObject json, String field) {
        return RequestedDate.in(json.get(field).getAsString()).orElseThrow();
    }

    private List<TimeSlot> slotsIn(JsonObject json) {
        if (!json.has("slots")) return List.of();
        return JsonTimeSlots.slotsIn(json.getAsJsonArray("slots"));
    }
}
