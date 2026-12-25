package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlGuardStore;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlGuardStoreTest {
    private static final Instant start = Instant.parse("2027-03-28T00:30:00Z");
    private final MySqlDatabase database = TestDatabase.connect();
    private final String employee = UUID.randomUUID().toString();
    private final SavedGuard second = new SavedGuard(UUID.randomUUID().toString(), new Guard(employee, start.plusSeconds(3600), start.plusSeconds(7200)));
    private final SavedGuard first = new SavedGuard(UUID.randomUUID().toString(), new Guard(employee, start, start.plusSeconds(3600)));
    private GuardStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlGuardStore(database).createTableIfMissing();
        store.add(second);
        store.add(first);
    }

    @AfterEach
    void removeGuards() {
        database.update("DELETE FROM guards WHERE employee_id = ?", employee);
    }

    @Test
    void findsThemAsTheyWereSavedAndInOrder() {
        assertThat(store.findOf(employee)).containsExactly(first, second);
        assertThat(store.findOf("missing")).isEmpty();
        assertThat(store.findAll()).contains(first, second);
        assertThat(store.find(second.id())).contains(second);
    }

    @Test
    void removesOnlyOne() {
        store.remove(first.id());

        assertThat(store.findOf(employee)).containsExactly(second);
        assertThat(store.find(first.id())).isEmpty();
    }
}
