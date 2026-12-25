package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;

import java.net.http.HttpResponse;

public class HttpEmployeeDirectory implements EmployeeDirectory {
    private static final String validId = "[A-Za-z0-9-]{1,64}";
    private static final int ok = 200;
    private static final int notFound = 404;
    private final ServiceClient service;

    public HttpEmployeeDirectory(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public boolean hasEmployee(String employeeId) {
        if (!employeeId.matches(validId)) return false;
        HttpResponse<String> answer = service.getAsManager("/employees/" + employeeId);
        if (answer.statusCode() != ok && answer.statusCode() != notFound) throw service.unexpected(answer);
        return answer.statusCode() == ok;
    }

    @Override
    public String centerOf(String employeeId) {
        HttpResponse<String> answer = service.getAsManager("/employees/" + employeeId);
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return JsonParser.parseString(answer.body()).getAsJsonObject().get("centerId").getAsString();
    }

    @Override
    public boolean hasTeam(String teamId) {
        HttpResponse<String> answer = service.getAsManager("/teams");
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return JsonParser.parseString(answer.body()).getAsJsonArray().asList().stream().anyMatch(team -> isTeam(team, teamId));
    }

    private boolean isTeam(JsonElement team, String teamId) {
        return team.getAsJsonObject().get("id").getAsString().equals(teamId);
    }
}
