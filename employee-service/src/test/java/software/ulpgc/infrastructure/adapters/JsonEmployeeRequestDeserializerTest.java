package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.EmployeeRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonEmployeeRequestDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonEmployeeRequestDeserializerTest {
    private final JsonEmployeeRequestDeserializer deserializer = new JsonEmployeeRequestDeserializer();

    @Test
    void readsAnEmployee() {
        assertThat(deserializer.deserialize("{\"code\":\" 000123 \",\"name\":\" Ana \",\"centerId\":\"office\",\"email\":\" ana@example.com \",\"password\":\"password-1\"}"))
                .contains(new EmployeeRequest("000123", "Ana", "office", "ana@example.com", "password-1"));
    }

    @Test
    void missingDataOrBrokenJsonIsEmpty() {
        assertThat(deserializer.deserialize("{\"name\":\"Ana\",\"centerId\":\"office\",\"email\":\" ana@example.com \",\"password\":\"password-1\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"code\":\"000123\",\"centerId\":\"office\",\"email\":\" ana@example.com \",\"password\":\"password-1\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"code\":\"000123\",\"name\":\"Ana\",\"email\":\" ana@example.com \",\"password\":\"password-1\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"code\":\"000123\",\"name\":\"Ana\",\"centerId\":\"office\",\"email\":\"ana@example.com\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"code\":\"000123\",\"name\":\"Ana\",\"centerId\":\"office\",\"password\":\"password-1\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
