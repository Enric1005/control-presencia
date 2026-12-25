package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.infrastructure.adapters.JsonEmployeeSerializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonEmployeeSerializerTest {
    private static final Employee employee = new Employee("1", "000123", "Ana", "office", "account-1", true);
    private static final String json = "{\"id\":\"1\",\"code\":\"000123\",\"name\":\"Ana\",\"centerId\":\"office\",\"active\":true}";
    private final JsonEmployeeSerializer serializer = new JsonEmployeeSerializer();

    @Test
    void writesOneAndAList() {
        assertThat(serializer.serialize(employee)).isEqualTo(json);
        assertThat(serializer.serialize(List.of(employee, employee))).isEqualTo("[" + json + "," + json + "]");
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
