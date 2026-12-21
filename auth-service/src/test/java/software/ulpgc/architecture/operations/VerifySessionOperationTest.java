package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.operations.VerifySessionOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class VerifySessionOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private static final Operation.Output rejected = Operation.Output.unauthorized(VerifySessionOperation.signInReason);
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();

    @Test
    void aValidTokenGivesTheAccountTheEmployeeAndTheRole() {
        accounts.add(new Account("account-1", "ana@example.com", "hash", Optional.of("employee-1"), Role.EMPLOYEE, true));
        sessions.add(new Session("token-1", "account-1", now.plusSeconds(1)));

        assertThat(verify("Bearer token-1"))
                .isEqualTo(Operation.Output.noContent(
                        Map.of("X-Account-Id", "account-1", "X-Employee-Id", "employee-1", "X-Role", "EMPLOYEE")));
    }

    @Test
    void anAccountWithoutEmployeeGivesAnEmptyEmployee() {
        accounts.add(new Account("account-1", "ana@example.com", "hash", Optional.empty(), Role.EMPLOYEE, true));
        sessions.add(new Session("token-1", "account-1", now.plusSeconds(1)));

        assertThat(verify("Bearer token-1").headers()).containsEntry("X-Employee-Id", "");
    }

    @Test
    void anExpiredSessionIsRejected() {
        accounts.add(new Account("account-1", "ana@example.com", "hash", Optional.empty(), Role.EMPLOYEE, true));
        sessions.add(new Session("token-1", "account-1", now));

        assertThat(verify("Bearer token-1")).isEqualTo(rejected);
    }

    @Test
    void aSessionOfAClosedAccountIsRejected() {
        accounts.add(new Account("account-1", "ana@example.com", "hash", Optional.empty(), Role.EMPLOYEE, false));
        sessions.add(new Session("token-1", "account-1", now.plusSeconds(1)));

        assertThat(verify("Bearer token-1")).isEqualTo(rejected);
    }

    @Test
    void aSessionWithoutAccountIsRejected() {
        sessions.add(new Session("token-1", "account-1", now.plusSeconds(1)));

        assertThat(verify("Bearer token-1")).isEqualTo(rejected);
    }

    @Test
    void aMissingUnknownOrMalformedTokenIsRejected() {
        assertThat(operation().execute(FakeInput.empty())).isEqualTo(rejected);
        assertThat(verify("Bearer token-1")).isEqualTo(rejected);
        assertThat(verify("Bearer ")).isEqualTo(rejected);
        assertThat(verify("token-1")).isEqualTo(rejected);
    }

    private Operation.Output verify(String authorization) {
        return operation().execute(FakeInput.withHeader("Authorization", authorization));
    }

    private VerifySessionOperation operation() {
        return new VerifySessionOperation(sessions, accounts, () -> now);
    }
}
