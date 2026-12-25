package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.AccountCreation;
import software.ulpgc.presence.architecture.ports.AccountDirectory;

import java.net.http.HttpResponse;

public class HttpAccountDirectory implements AccountDirectory {
    private static final int created = 201;
    private static final int noContent = 204;
    private static final int badRequest = 400;
    private static final int conflict = 409;
    private final ServiceClient service;

    public HttpAccountDirectory(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public AccountCreation create(String email, String password, String employeeId) {
        HttpResponse<String> answer = service.post("/accounts", jsonOf(email, password, employeeId));
        if (answer.statusCode() == badRequest || answer.statusCode() == conflict) return AccountCreation.rejected(answer.body());
        if (answer.statusCode() != created) throw service.unexpected(answer);
        return AccountCreation.created(JsonParser.parseString(answer.body()).getAsJsonObject().get("id").getAsString());
    }

    @Override
    public void close(String accountId) {
        HttpResponse<String> answer = service.post("/accounts/" + accountId + "/closing", "");
        if (answer.statusCode() != noContent) throw service.unexpected(answer);
    }

    private String jsonOf(String email, String password, String employeeId) {
        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("password", password);
        json.addProperty("employeeId", employeeId);
        return json.toString();
    }
}
