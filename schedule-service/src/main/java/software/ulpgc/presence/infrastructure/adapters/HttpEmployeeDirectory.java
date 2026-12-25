package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;

import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class HttpEmployeeDirectory implements EmployeeDirectory {
    private static final String validId = "[A-Za-z0-9-]{1,64}";
    private static final int ok = 200;
    private static final int notFound = 404;
    private final ServiceClient service;

    public HttpEmployeeDirectory(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public Optional<Employee> find(String employeeId) {
        if (!employeeId.matches(validId)) return Optional.empty();
        HttpResponse<String> answer = service.getAsManager("/employees/" + employeeId);
        if (answer.statusCode() == notFound) return Optional.empty();
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return Optional.of(employeeIn(JsonParser.parseString(answer.body())));
    }

    @Override
    public List<Employee> findAll() {
        return listAt("/employees").asList().stream().map(this::employeeIn).toList();
    }

    @Override
    public boolean hasTeam(String teamId) {
        return listAt("/teams").asList().stream().anyMatch(team -> textIn(team, "id").equals(teamId));
    }

    @Override
    public Map<String, List<TeamMembership>> membershipsBetween(LocalDate from, LocalDate to) {
        Map<String, List<TeamMembership>> memberships = new HashMap<>();
        for (JsonElement json : listAt("/team-memberships?from=" + from + "&to=" + to)) {
            memberships.computeIfAbsent(textIn(json, "employeeId"), id -> new ArrayList<>()).add(membershipIn(json));
        }
        return memberships;
    }

    private JsonArray listAt(String path) {
        HttpResponse<String> answer = service.getAsManager(path);
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return JsonParser.parseString(answer.body()).getAsJsonArray();
    }

    private Employee employeeIn(JsonElement json) {
        return new Employee(textIn(json, "id"), textIn(json, "centerId"), json.getAsJsonObject().get("active").getAsBoolean());
    }

    private TeamMembership membershipIn(JsonElement json) {
        JsonObject membership = json.getAsJsonObject();
        Optional<LocalDate> to = Optional.ofNullable(membership.get("to")).map(date -> LocalDate.parse(date.getAsString()));
        return new TeamMembership(textIn(json, "teamId"), LocalDate.parse(textIn(json, "from")), to);
    }

    private String textIn(JsonElement json, String field) {
        return json.getAsJsonObject().get(field).getAsString();
    }
}
