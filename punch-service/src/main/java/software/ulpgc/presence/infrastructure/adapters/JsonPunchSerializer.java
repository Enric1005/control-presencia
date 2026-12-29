package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.ports.PunchSerializer;

import java.util.List;

public class JsonPunchSerializer implements PunchSerializer {

    @Override
    public String serialize(Punch punch) {
        return jsonOf(punch).toString();
    }

    @Override
    public String serialize(List<Punch> punches) {
        JsonArray json = new JsonArray();
        for (Punch punch : punches) {
            json.add(jsonOf(punch));
        }
        return json.toString();
    }

    private JsonObject jsonOf(Punch punch) {
        JsonObject json = new JsonObject();
        json.addProperty("id", punch.id());
        json.addProperty("employeeId", punch.employeeId());
        json.addProperty("workdayDate", punch.workdayDate().toString());
        json.addProperty("slotStart", punch.slotStart().toString());
        json.addProperty("type", punch.type().name());
        json.addProperty("at", punch.at().toString());
        json.addProperty("recordedAt", punch.recordedAt().toString());
        json.addProperty("origin", punch.origin().name());
        punch.authorId().ifPresent(authorId -> json.addProperty("authorId", authorId));
        punch.reason().ifPresent(reason -> json.addProperty("reason", reason));
        punch.replacesId().ifPresent(replacesId -> json.addProperty("replacesId", replacesId));
        return json;
    }
}
