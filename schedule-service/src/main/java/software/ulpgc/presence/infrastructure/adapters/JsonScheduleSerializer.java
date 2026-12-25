package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;

import java.util.List;

public class JsonScheduleSerializer implements ScheduleSerializer {

    @Override
    public String serialize(SavedSchedule schedule) {
        return jsonOf(schedule).toString();
    }

    @Override
    public String serialize(List<SavedSchedule> schedules) {
        JsonArray json = new JsonArray();
        for (SavedSchedule schedule : schedules) {
            json.add(jsonOf(schedule));
        }
        return json.toString();
    }

    private JsonObject jsonOf(SavedSchedule schedule) {
        JsonObject json = new JsonObject();
        json.addProperty("id", schedule.id());
        json.addProperty("name", schedule.name());
        json.add("schedule", JsonParser.parseString(schedule.data()));
        return json;
    }
}
