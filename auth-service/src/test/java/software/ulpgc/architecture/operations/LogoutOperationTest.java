package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.operations.LogoutOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class LogoutOperationTest {
    private final InMemorySessionStore sessions = new InMemorySessionStore();

    @Test
    void removesOnlyThatSession() {
        sessions.add(new Session("token-1", "account-1", Instant.MAX));
        sessions.add(new Session("token-2", "account-1", Instant.MAX));

        assertThat(logout("token-1")).isEqualTo(Operation.Output.noContent());
        assertThat(sessions.find("token-1")).isEmpty();
        assertThat(sessions.find("token-2")).isPresent();
    }

    @Test
    void anUnknownTokenIsAlreadyClosed() {
        assertThat(logout("token-1")).isEqualTo(Operation.Output.noContent());
    }

    private Operation.Output logout(String token) {
        return new LogoutOperation(sessions).execute(FakeInput.withPathParam("token", token));
    }
}
