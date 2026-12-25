package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlAssignmentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlAssignmentStoreTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private final MySqlDatabase database = TestDatabase.connect();
    private final String target = UUID.randomUUID().toString();
    private final SavedAssignment june = saved(Assignment.forEmployee("office", target, mayFirst.plusMonths(1), Optional.empty()));
    private final SavedAssignment may = saved(Assignment.forEmployee("office", target, mayFirst, Optional.of(mayFirst.plusDays(30))));
    private final SavedAssignment team = saved(Assignment.forTeam("office", target, mayFirst, Optional.empty()));
    private AssignmentStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlAssignmentStore(database).createTableIfMissing();
        store.add(june);
        store.add(may);
        store.add(team);
    }

    @AfterEach
    void removeAssignments() {
        database.update("DELETE FROM assignments WHERE employee_id = ? OR team_id = ?", target, target);
    }

    @Test
    void findsThoseOfAnEmployeeOrATeamInOrder() {
        assertThat(store.findOf(Optional.of(target), Optional.empty())).containsExactly(may, june);
        assertThat(store.findOf(Optional.empty(), Optional.of(target))).containsExactly(team);
        assertThat(store.findAll()).contains(may, june, team);
    }

    @Test
    void endingChangesOnlyTheLastDayOfThatAssignment() {
        store.end(june.id(), mayFirst.plusMonths(2));

        assertThat(store.find(june.id()).orElseThrow().assignment().to()).contains(mayFirst.plusMonths(2));
        assertThat(store.find(team.id())).contains(team);
        assertThat(store.find("missing")).isEmpty();
    }

    private static SavedAssignment saved(Assignment assignment) {
        return new SavedAssignment(UUID.randomUUID().toString(), assignment);
    }
}
