package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.infrastructure.adapters.JsonAccountSerializer;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonAccountSerializerTest {

    @Test
    void writesTheIdentifiersWithoutTheEmailOrThePasswordHash() {
        Account account = new Account("account-1", "ana@example.com", "hash", Optional.of("employee-1"));

        assertThat(new JsonAccountSerializer().serialize(account)).isEqualTo("{\"id\":\"account-1\",\"employeeId\":\"employee-1\"}");
    }
}
