package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.PasswordChange;
import software.ulpgc.presence.architecture.ports.PasswordChangeDeserializer;

import java.util.Optional;

public class JsonPasswordChangeDeserializer implements PasswordChangeDeserializer {
    @Override
    public Optional<PasswordChange> deserialize(String body) {
        try {
            return Optional.of(passwordChangeIn(JsonParser.parseString(body).getAsJsonObject())).filter(this::isComplete);
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private PasswordChange passwordChangeIn(JsonObject json) {
        return new PasswordChange(json.get("currentPassword").getAsString(), json.get("newPassword").getAsString());
    }

    private boolean isComplete(PasswordChange passwordChange) {
        return !passwordChange.currentPassword().isEmpty() && !passwordChange.newPassword().isEmpty();
    }
}
