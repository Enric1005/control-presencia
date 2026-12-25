package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.ports.AssignmentSerializer;

import java.util.List;

public class JsonAssignmentSerializer implements AssignmentSerializer {

    @Override
    public String serialize(SavedAssignment assignment) {
        return jsonOf(assignment).toString();
    }

    @Override
    public String serialize(List<SavedAssignment> assignments) {
        JsonArray json = new JsonArray();
        for (SavedAssignment assignment : assignments) {
            json.add(jsonOf(assignment));
        }
        return json.toString();
    }

    private JsonObject jsonOf(SavedAssignment saved) {
        Assignment assignment = saved.assignment();
        JsonObject json = new JsonObject();
        json.addProperty("id", saved.id());
        json.addProperty("scheduleId", assignment.scheduleId());
        assignment.employeeId().ifPresent(id -> json.addProperty("employeeId", id));
        assignment.teamId().ifPresent(id -> json.addProperty("teamId", id));
        json.addProperty("from", assignment.from().toString());
        assignment.to().ifPresent(to -> json.addProperty("to", to.toString()));
        return json;
    }
}
