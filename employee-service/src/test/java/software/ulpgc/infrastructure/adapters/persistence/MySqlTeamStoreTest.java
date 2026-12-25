package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.ports.TeamStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlTeamStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlTeamStoreTest {
    private final MySqlDatabase database = TestDatabase.connect();
    private final Team kitchen = new Team(UUID.randomUUID().toString(), "Cocina");
    private final Team bar = new Team(UUID.randomUUID().toString(), "Barra");
    private TeamStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlTeamStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeTeams() {
        database.update("DELETE FROM teams WHERE team_id IN (?, ?)", kitchen.id(), bar.id());
    }

    @Test
    void findsAllTheTeamsOrderedByName() {
        store.add(kitchen);
        store.add(bar);

        assertThat(store.findAll()).containsSubsequence(bar, kitchen);
    }
}
