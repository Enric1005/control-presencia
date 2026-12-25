package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.EmployeeRequest;
import software.ulpgc.presence.architecture.ports.EmployeeRequestDeserializer;

import java.util.Optional;

public class JsonEmployeeRequestDeserializer implements EmployeeRequestDeserializer {

    @Override
    public Optional<EmployeeRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private EmployeeRequest requestIn(JsonObject json) {
        return new EmployeeRequest(
                json.get("code").getAsString().strip(),
                json.get("name").getAsString().strip(),
                json.get("centerId").getAsString().strip(),
                json.get("email").getAsString().strip(),
                json.get("password").getAsString());
    }
}
