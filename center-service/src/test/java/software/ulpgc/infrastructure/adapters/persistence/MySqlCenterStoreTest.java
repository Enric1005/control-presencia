package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlCenterStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlCenterStoreTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private final MySqlDatabase database = TestDatabase.connect();
    private final Center office = new Center(UUID.randomUUID().toString(), "Oficina", canary, Optional.of(LocalTime.of(16, 0)));
    private final Center hospital = new Center(UUID.randomUUID().toString(), "Hospital", canary, Optional.empty());
    private CenterStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlCenterStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeCenters() {
        database.update("DELETE FROM centers WHERE center_id IN (?, ?)", office.id(), hospital.id());
    }

    @Test
    void addsACenterAndFindsIt() {
        store.add(office);

        assertThat(store.find(office.id())).contains(office);
    }

    @Test
    void keepsACenterThatNeverCloses() {
        store.add(hospital);

        assertThat(store.find(hospital.id())).contains(hospital);
    }

    @Test
    void anUnknownCenterIsEmpty() {
        assertThat(store.find("missing")).isEmpty();
    }

    @Test
    void findsAllTheCentersOrderedByName() {
        store.add(office);
        store.add(hospital);

        assertThat(store.findAll()).containsSubsequence(hospital, office);
    }
}
