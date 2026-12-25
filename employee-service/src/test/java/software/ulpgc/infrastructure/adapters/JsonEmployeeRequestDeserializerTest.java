package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.EmployeeRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonEmployeeRequestDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonEmployeeRequestDeserializerTest {
    private final JsonEmployeeRequestDeserializer deserializer = new JsonEmployeeRequestDeserializer();

    @Test
    void readsAnEmployee() {
        assertThat(deserializer.deserialize("{\"code\":\" 000123 \",\"name\":\" Ana \",\"centerId\":\"office\"}"))
                .contains(new EmployeeRequest("000123", "Ana", "office"));
    }

    @Test
    void missingDataOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{\"name\":\"Ana\",\"centerId\":\"office\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"code\":\"000123\",\"centerId\":\"office\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"code\":\"000123\",\"name\":\"Ana\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
