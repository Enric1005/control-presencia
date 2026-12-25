package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.ports.EmployeeSerializer;

import java.util.List;

public class JsonEmployeeSerializer implements EmployeeSerializer {

    @Override
    public String serialize(Employee employee) {
        return jsonOf(employee).toString();
    }

    @Override
    public String serialize(List<Employee> employees) {
        JsonArray json = new JsonArray();
        for (Employee employee : employees) {
            json.add(jsonOf(employee));
        }
        return json.toString();
    }

    private JsonObject jsonOf(Employee employee) {
        JsonObject json = new JsonObject();
        json.addProperty("id", employee.id());
        json.addProperty("code", employee.code());
        json.addProperty("name", employee.name());
        json.addProperty("centerId", employee.centerId());
        json.addProperty("active", employee.active());
        return json;
    }
}
