package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.ports.ExceptionSerializer;

import java.util.List;

public class JsonExceptionSerializer implements ExceptionSerializer {

    @Override
    public String serialize(SavedException exception) {
        return jsonOf(exception).toString();
    }

    @Override
    public String serialize(List<SavedException> exceptions) {
        JsonArray json = new JsonArray();
        for (SavedException exception : exceptions) {
            json.add(jsonOf(exception));
        }
        return json.toString();
    }

    private JsonObject jsonOf(SavedException saved) {
        ScheduleException exception = saved.exception();
        JsonObject json = new JsonObject();
        json.addProperty("id", saved.id());
        json.addProperty("employeeId", exception.employeeId());
        json.addProperty("from", exception.from().toString());
        json.addProperty("to", exception.to().toString());
        json.addProperty("reason", exception.reason());
        json.add("slots", JsonTimeSlots.jsonOf(exception.slots()));
        return json;
    }
}
