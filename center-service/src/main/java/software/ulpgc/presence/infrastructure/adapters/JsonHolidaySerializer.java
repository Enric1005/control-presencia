package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.ports.HolidaySerializer;

import java.util.List;

public class JsonHolidaySerializer implements HolidaySerializer {

    @Override
    public String serialize(Holiday holiday) {
        return jsonOf(holiday).toString();
    }

    @Override
    public String serialize(List<Holiday> holidays) {
        JsonArray json = new JsonArray();
        for (Holiday holiday : holidays) {
            json.add(jsonOf(holiday));
        }
        return json.toString();
    }

    private JsonObject jsonOf(Holiday holiday) {
        JsonObject json = new JsonObject();
        json.addProperty("date", holiday.date().toString());
        json.addProperty("name", holiday.name());
        return json;
    }
}
