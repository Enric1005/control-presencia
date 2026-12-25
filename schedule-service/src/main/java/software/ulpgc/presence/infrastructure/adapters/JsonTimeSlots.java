package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class JsonTimeSlots {

    private JsonTimeSlots() {
    }

    public static List<TimeSlot> slotsIn(JsonArray json) {
        List<TimeSlot> slots = new ArrayList<>();
        for (JsonElement slot : json) {
            slots.add(slotIn(slot));
        }
        return slots;
    }

    public static TimeSlot slotIn(JsonElement json) {
        return new TimeSlot(timeIn(json, "start"), timeIn(json, "end"));
    }

    public static JsonArray jsonOf(List<TimeSlot> slots) {
        JsonArray json = new JsonArray();
        for (TimeSlot slot : slots) {
            json.add(jsonOf(slot));
        }
        return json;
    }

    private static JsonObject jsonOf(TimeSlot slot) {
        JsonObject json = new JsonObject();
        json.addProperty("start", slot.start().toString());
        json.addProperty("end", slot.end().toString());
        return json;
    }

    private static LocalTime timeIn(JsonElement slot, String field) {
        return LocalTime.parse(slot.getAsJsonObject().get(field).getAsString());
    }
}
