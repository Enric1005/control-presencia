package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.ports.AccountSerializer;

public class JsonAccountSerializer implements AccountSerializer {

    @Override
    public String serialize(Account account) {
        JsonObject json = new JsonObject();
        json.addProperty("id", account.id());
        json.addProperty("employeeId", account.employeeId().orElse(null));
        json.addProperty("role", account.role().name());
        return json.toString();
    }
}
