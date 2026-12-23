package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.ports.CenterSerializer;

import java.time.LocalTime;
import java.util.List;

public class JsonCenterSerializer implements CenterSerializer {

    @Override
    public String serialize(Center center) {
        return jsonOf(center).toString();
    }

    @Override
    public String serialize(List<Center> centers) {
        JsonArray json = new JsonArray();
        for (Center center : centers) {
            json.add(jsonOf(center));
        }
        return json.toString();
    }

    private JsonObject jsonOf(Center center) {
        JsonObject json = new JsonObject();
        json.addProperty("id", center.id());
        json.addProperty("name", center.name());
        json.addProperty("timeZone", center.timeZone().toString());
        json.addProperty("closingTime", center.closingTime().map(LocalTime::toString).orElse(null));
        return json;
    }
}
