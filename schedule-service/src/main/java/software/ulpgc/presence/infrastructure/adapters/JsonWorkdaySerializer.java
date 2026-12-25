package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.workday.EmployeeWorkday;
import software.ulpgc.presence.architecture.model.workday.WorkdaySlot;
import software.ulpgc.presence.architecture.ports.WorkdaySerializer;

import java.util.List;

public class JsonWorkdaySerializer implements WorkdaySerializer {

    @Override
    public String serialize(List<EmployeeWorkday> workdays) {
        JsonArray json = new JsonArray();
        for (EmployeeWorkday workday : workdays) {
            json.add(jsonOf(workday));
        }
        return json.toString();
    }

    private JsonObject jsonOf(EmployeeWorkday workday) {
        JsonObject json = new JsonObject();
        json.addProperty("employeeId", workday.employeeId());
        json.addProperty("date", workday.workday().date().toString());
        json.add("slots", slotsOf(workday.workday().slots()));
        return json;
    }

    private JsonArray slotsOf(List<WorkdaySlot> slots) {
        JsonArray json = new JsonArray();
        for (WorkdaySlot slot : slots) {
            json.add(jsonOf(slot));
        }
        return json;
    }

    private JsonObject jsonOf(WorkdaySlot slot) {
        JsonObject json = new JsonObject();
        json.addProperty("startsAt", slot.startsAt().toString());
        json.addProperty("endsAt", slot.endsAt().toString());
        json.addProperty("exitAt", slot.exitAt().toString());
        json.addProperty("closeAt", slot.closeAt().toString());
        return json;
    }
}
