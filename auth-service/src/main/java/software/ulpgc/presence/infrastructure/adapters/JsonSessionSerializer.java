package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.ports.SessionSerializer;

public class JsonSessionSerializer implements SessionSerializer {

    @Override
    public String serialize(Session session, Account account) {
        JsonObject json = new JsonObject();
        json.addProperty("token", session.token());
        json.addProperty("accountId", account.id());
        json.addProperty("employeeId", account.employeeId().orElse(null));
        json.addProperty("role", account.role().name());
        json.addProperty("expiresAt", session.expiresAt().toString());
        return json.toString();
    }
}
