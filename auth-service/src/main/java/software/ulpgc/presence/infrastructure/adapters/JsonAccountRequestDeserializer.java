package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.AccountRequest;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.ports.AccountRequestDeserializer;

import java.util.Optional;

public class JsonAccountRequestDeserializer implements AccountRequestDeserializer {

    @Override
    public Optional<AccountRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private AccountRequest requestIn(JsonObject json) {
        return new AccountRequest(json.get("email").getAsString().strip(), json.get("password").getAsString(),
                employeeIdIn(json), roleIn(json));
    }

    private Optional<String> employeeIdIn(JsonObject json) {
        return Optional.ofNullable(json.get("employeeId")).filter(id -> !id.isJsonNull()).map(JsonElement::getAsString);
    }

    private Role roleIn(JsonObject json) {
        return Optional.ofNullable(json.get("role"))
                .filter(role -> !role.isJsonNull())
                .map(JsonElement::getAsString)
                .map(Role::valueOf)
                .orElse(Role.EMPLOYEE);
    }
}
