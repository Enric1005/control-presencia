package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.AccountRequest;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.infrastructure.adapters.JsonAccountRequestDeserializer;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonAccountRequestDeserializerTest {
    private final JsonAccountRequestDeserializer deserializer = new JsonAccountRequestDeserializer();

    @Test
    void readsTheAccountOfAnEmployee() {
        assertThat(deserializer.deserialize("{\"email\":\" ana@example.com \",\"password\":\"12345678\",\"employeeId\":\"employee-1\"}"))
                .contains(new AccountRequest("ana@example.com", "12345678", Optional.of("employee-1"), Role.EMPLOYEE));
    }

    @Test
    void theEmployeeIsOptional() {
        AccountRequest withoutEmployee = new AccountRequest("ana@example.com", "12345678", Optional.empty(), Role.EMPLOYEE);

        assertThat(deserializer.deserialize("{\"email\":\"ana@example.com\",\"password\":\"12345678\"}")).contains(withoutEmployee);
        assertThat(deserializer.deserialize("{\"email\":\"ana@example.com\",\"password\":\"12345678\",\"employeeId\":null}"))
                .contains(withoutEmployee);
    }

    @Test
    void readsTheRole() {
        assertThat(requestWithRole("\"MANAGER\"")).contains(new AccountRequest("ana@example.com", "12345678", Optional.empty(), Role.MANAGER));
        assertThat(requestWithRole("null")).contains(new AccountRequest("ana@example.com", "12345678", Optional.empty(), Role.EMPLOYEE));
    }

    @Test
    void anUnknownRoleIsEmpty() {
        assertThat(requestWithRole("\"BOSS\"")).isEmpty();
    }

    @Test
    void incompleteOrUnreadableRequestsAreEmpty() {
        assertThat(deserializer.deserialize("{\"email\":\"ana@example.com\"}")).isEmpty();
        assertThat(deserializer.deserialize("not json")).isEmpty();
        assertThat(deserializer.deserialize("")).isEmpty();
    }

    private Optional<AccountRequest> requestWithRole(String role) {
        return deserializer.deserialize("{\"email\":\"ana@example.com\",\"password\":\"12345678\",\"role\":" + role + "}");
    }
}
