package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Credentials;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.operations.LoginOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class LoginOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();

    @BeforeEach
    void addAccount() {
        accounts.add(new Account("account-1", "ana@example.com", "hash of 12345678", Optional.of("employee-1"), Role.EMPLOYEE, true));
    }

    @Test
    void startsASessionOfSevenDays() {
        Operation.Output output = login(Optional.of(new Credentials("ana@example.com", "12345678")));

        assertThat(output).isEqualTo(Operation.Output.created("token-1 of account-1"));
        assertThat(sessions.find("token-1")).contains(new Session("token-1", "account-1", Instant.parse("2026-12-15T10:00:00Z")));
    }

    @Test
    void aWrongPasswordAndAnUnknownEmailGetTheSameAnswer() {
        Operation.Output wrong = Operation.Output.unauthorized(LoginOperation.wrongReason);

        assertThat(login(Optional.of(new Credentials("ana@example.com", "87654321")))).isEqualTo(wrong);
        assertThat(login(Optional.of(new Credentials("luis@example.com", "12345678")))).isEqualTo(wrong);
        assertThat(sessions.find("token-1")).isEmpty();
    }

    @Test
    void aClosedAccountGetsTheAnswerOfAWrongPassword() {
        accounts.add(new Account("account-2", "luis@example.com", "hash of 12345678", Optional.empty(), Role.EMPLOYEE, false));

        assertThat(login(Optional.of(new Credentials("luis@example.com", "12345678"))))
                .isEqualTo(Operation.Output.unauthorized(LoginOperation.wrongReason));
        assertThat(sessions.find("token-1")).isEmpty();
    }

    @Test
    void missingCredentialsAreABadRequest() {
        assertThat(login(Optional.empty())).isEqualTo(Operation.Output.badRequest(LoginOperation.missingReason));
    }

    @Test
    void removesTheExpiredSessions() {
        sessions.add(new Session("expired", "account-1", now));
        sessions.add(new Session("valid", "account-1", now.plusSeconds(1)));

        login(Optional.of(new Credentials("ana@example.com", "12345678")));

        assertThat(sessions.find("expired")).isEmpty();
        assertThat(sessions.find("valid")).isPresent();
    }

    private Operation.Output login(Optional<Credentials> credentials) {
        return new LoginOperation(body -> credentials, accounts, new FakePasswordHasher(), () -> "token-1", () -> now, sessions,
                (session, account) -> session.token() + " of " + account.id()).execute(FakeInput.empty());
    }
}
