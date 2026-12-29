package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Optional;

public class JsonIncidentText {
    private static final int maxLength = 500;

    private JsonIncidentText() {
    }

    public static Optional<String> in(JsonObject json, String name) {
        JsonElement value = json.get(name);
        if (value == null || value.isJsonNull()) return Optional.empty();
        return Optional.of(shortEnough(value.getAsString().strip())).filter(text -> !text.isEmpty());
    }

    private static String shortEnough(String text) {
        return Optional.of(text).filter(value -> value.length() <= maxLength).orElseThrow();
    }
}
