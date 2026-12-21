package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.Credentials;
import software.ulpgc.presence.architecture.ports.CredentialsDeserializer;

import java.util.Optional;

public class JsonCredentialsDeserializer implements CredentialsDeserializer {

    @Override
    public Optional<Credentials> deserialize(String body) {
        try {
            return Optional.of(credentialsIn(JsonParser.parseString(body).getAsJsonObject())).filter(this::isComplete);
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private Credentials credentialsIn(JsonObject json) {
        return new Credentials(json.get("email").getAsString().strip(), json.get("password").getAsString());
    }

    private boolean isComplete(Credentials credentials) {
        return !credentials.email().isEmpty() && !credentials.password().isEmpty();
    }
}
