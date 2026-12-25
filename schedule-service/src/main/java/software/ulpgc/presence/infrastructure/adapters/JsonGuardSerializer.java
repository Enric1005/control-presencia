package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.ports.GuardSerializer;

import java.util.List;

public class JsonGuardSerializer implements GuardSerializer {

    @Override
    public String serialize(SavedGuard guard) {
        return jsonOf(guard).toString();
    }

    @Override
    public String serialize(List<SavedGuard> guards) {
        JsonArray json = new JsonArray();
        for (SavedGuard guard : guards) {
            json.add(jsonOf(guard));
        }
        return json.toString();
    }

    private JsonObject jsonOf(SavedGuard saved) {
        JsonObject json = new JsonObject();
        json.addProperty("id", saved.id());
        json.addProperty("employeeId", saved.guard().employeeId());
        json.addProperty("startsAt", saved.guard().startsAt().toString());
        json.addProperty("endsAt", saved.guard().endsAt().toString());
        return json;
    }
}
