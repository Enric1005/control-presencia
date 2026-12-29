package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class JsonPunchFields {
    private static final int maxReasonLength = 500;

    private JsonPunchFields() {
    }

    public static Instant instantIn(JsonObject json) {
        Instant instant = Instant.parse(json.get("at").getAsString()).truncatedTo(ChronoUnit.SECONDS);
        return Optional.of(instant).filter(JsonPunchFields::isStorable).orElseThrow();
    }

    public static String reasonIn(JsonObject json) {
        String reason = json.get("reason").getAsString().strip();
        return Optional.of(reason).filter(text -> !text.isEmpty() && text.length() <= maxReasonLength).orElseThrow();
    }

    private static boolean isStorable(Instant instant) {
        return RequestedDate.in(instant.atOffset(ZoneOffset.UTC).toLocalDate().toString()).isPresent();
    }
}
