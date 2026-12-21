package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.infrastructure.adapters.JsonSessionSerializer;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonSessionSerializerTest {

    @Test
    void writesTheTokenTheIdentifiersAndTheExpiration() {
        Session session = new Session("token-1", "account-1", Instant.parse("2026-12-15T10:00:00Z"));
        Account account = new Account("account-1", "ana@example.com", "hash", Optional.of("employee-1"), Role.EMPLOYEE, true);

        assertThat(new JsonSessionSerializer().serialize(session, account))
                .isEqualTo("{\"token\":\"token-1\",\"accountId\":\"account-1\",\"employeeId\":\"employee-1\",\"role\":\"EMPLOYEE\",\"expiresAt\":\"2026-12-15T10:00:00Z\"}");
    }
}
