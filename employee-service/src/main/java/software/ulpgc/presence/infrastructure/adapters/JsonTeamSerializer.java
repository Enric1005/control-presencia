package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.ports.TeamSerializer;

import java.util.List;

public class JsonTeamSerializer implements TeamSerializer {

    @Override
    public String serialize(Team team) {
        return jsonOf(team).toString();
    }

    @Override
    public String serialize(List<Team> teams) {
        JsonArray json = new JsonArray();
        for (Team team : teams) {
            json.add(jsonOf(team));
        }
        return json.toString();
    }

    private JsonObject jsonOf(Team team) {
        JsonObject json = new JsonObject();
        json.addProperty("id", team.id());
        json.addProperty("name", team.name());
        return json;
    }
}
