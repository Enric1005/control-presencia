package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.ports.SessionStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlSessionStore;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlSessionStoreTest {
    private static final Instant longAgo = Instant.parse("2000-01-01T10:00:00Z");
    private final MySqlDatabase database = TestDatabase.connect();
    private final String token = "Test_" + UUID.randomUUID();
    private final String accountId = "account of " + token;
    private SessionStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlSessionStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeSessions() {
        database.update("DELETE FROM sessions WHERE account_id = ?", accountId);
    }

    @Test
    void addsASessionAndFindsIt() {
        Session session = new Session(token, accountId, Instant.parse("2026-12-15T10:00:00Z"));

        store.add(session);

        assertThat(store.find(token)).contains(session);
    }

    @Test
    void removesASession() {
        store.add(new Session(token, accountId, longAgo));

        store.remove(token);

        assertThat(store.find(token)).isEmpty();
    }

    @Test
    void removesOnlyTheExpiredSessions() {
        store.add(new Session(token, accountId, longAgo));
        store.add(new Session(token + "v", accountId, longAgo.plusSeconds(1)));

        store.removeExpiredAt(longAgo);

        assertThat(store.find(token)).isEmpty();
        assertThat(store.find(token + "v")).isPresent();
    }

    @Test
    void distinguishesCapitalLettersInTheToken() {
        store.add(new Session(token, accountId, longAgo));

        assertThat(store.find(token.toLowerCase())).isEmpty();
    }
}
