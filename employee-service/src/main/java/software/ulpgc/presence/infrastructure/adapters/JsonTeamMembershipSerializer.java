package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.ports.TeamMembershipSerializer;

import java.util.List;

public class JsonTeamMembershipSerializer implements TeamMembershipSerializer {

    @Override
    public String serialize(List<TeamMembership> memberships) {
        JsonArray json = new JsonArray();
        for (TeamMembership membership : memberships) {
            json.add(jsonOf(membership));
        }
        return json.toString();
    }

    private JsonObject jsonOf(TeamMembership membership) {
        JsonObject json = new JsonObject();
        json.addProperty("employeeId", membership.employeeId());
        json.addProperty("teamId", membership.teamId());
        json.addProperty("from", membership.from().toString());
        membership.to().ifPresent(to -> json.addProperty("to", to.toString()));
        return json;
    }
}
