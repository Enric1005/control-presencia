package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.guard.GuardRequest;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.GuardRequestDeserializer;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class JsonGuardRequestDeserializer implements GuardRequestDeserializer {

    @Override
    public Optional<GuardRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject())).filter(this::hasStorableDates);
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private GuardRequest requestIn(JsonObject json) {
        return new GuardRequest(json.get("employeeId").getAsString(), instantIn(json, "startsAt"), instantIn(json, "endsAt"));
    }

    private Instant instantIn(JsonObject json, String field) {
        return Instant.parse(json.get(field).getAsString()).truncatedTo(ChronoUnit.MINUTES);
    }

    private boolean hasStorableDates(GuardRequest request) {
        return isStorable(request.startsAt()) && isStorable(request.endsAt());
    }

    private boolean isStorable(Instant instant) {
        return RequestedDate.in(instant.atOffset(ZoneOffset.UTC).toLocalDate().toString()).isPresent();
    }
}
