package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;

import java.util.List;

public class JsonIncidentSerializer implements IncidentSerializer {

    @Override
    public String serialize(Incident incident) {
        return jsonOf(incident).toString();
    }

    @Override
    public String serialize(List<Incident> incidents) {
        JsonArray json = new JsonArray();
        for (Incident incident : incidents) {
            json.add(jsonOf(incident));
        }
        return json.toString();
    }

    private JsonObject jsonOf(Incident incident) {
        JsonObject json = new JsonObject();
        json.addProperty("id", incident.id());
        json.addProperty("employeeId", incident.employeeId());
        json.addProperty("workdayDate", incident.workdayDate().toString());
        json.addProperty("slotStart", incident.slotStart().toString());
        json.addProperty("type", incident.type().name());
        json.addProperty("status", incident.status().name());
        json.add("changes", jsonOf(incident.changes()));
        return json;
    }

    private JsonArray jsonOf(List<IncidentChange> changes) {
        JsonArray json = new JsonArray();
        for (IncidentChange change : changes) {
            json.add(jsonOf(change));
        }
        return json;
    }

    private JsonObject jsonOf(IncidentChange change) {
        JsonObject json = new JsonObject();
        json.addProperty("status", change.status().name());
        json.addProperty("at", change.at().toString());
        change.authorId().ifPresent(authorId -> json.addProperty("authorId", authorId));
        change.text().ifPresent(text -> json.addProperty("text", text));
        return json;
    }
}
