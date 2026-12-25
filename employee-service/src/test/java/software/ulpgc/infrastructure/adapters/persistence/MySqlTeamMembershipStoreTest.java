package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlTeamMembershipStore;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlTeamMembershipStoreTest {
    private static final LocalDate firstOfJune = LocalDate.of(2027, 6, 1);
    private final MySqlDatabase database = TestDatabase.connect();
    private final String employeeId = UUID.randomUUID().toString();
    private final TeamMembership kitchen = new TeamMembership(UUID.randomUUID().toString(), employeeId, "kitchen", firstOfJune.minusMonths(5), Optional.empty());
    private final TeamMembership endedKitchen = kitchen.endingOn(firstOfJune.minusDays(1));
    private final TeamMembership bar = new TeamMembership(UUID.randomUUID().toString(), employeeId, "bar", firstOfJune, Optional.empty());
    private TeamMembershipStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlTeamMembershipStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeMemberships() {
        database.update("DELETE FROM team_memberships WHERE employee_id = ?", employeeId);
    }

    @Test
    void findsTheLastMembership() {
        assertThat(store.findLast(employeeId)).isEmpty();

        store.save(bar);
        store.save(endedKitchen);

        assertThat(store.findLast(employeeId)).contains(bar);
    }

    @Test
    void savingAgainUpdatesTheLastDay() {
        store.save(kitchen);
        store.save(endedKitchen);

        assertThat(store.findLast(employeeId)).contains(endedKitchen);
        assertThat(store.findBetween(firstOfJune.minusMonths(1), firstOfJune)).containsExactly(endedKitchen);
    }

    @Test
    void findsTheMembershipsOfThoseDays() {
        store.save(endedKitchen);
        store.save(bar);

        assertThat(store.findBetween(firstOfJune.minusDays(1), firstOfJune.minusDays(1))).containsExactly(endedKitchen);
        assertThat(store.findBetween(firstOfJune, firstOfJune)).containsExactly(bar);
        assertThat(store.findBetween(firstOfJune.minusDays(1), firstOfJune)).containsExactly(endedKitchen, bar);
    }

    @Test
    void endingAllKeepsWhatHadFinishedAndForgetsWhatHadNotStarted() {
        store.save(endedKitchen);
        store.save(bar);

        store.endAllOf(employeeId, firstOfJune);
        assertThat(store.findBetween(firstOfJune.minusDays(1), firstOfJune.plusYears(1))).containsExactly(endedKitchen, bar.endingOn(firstOfJune));

        store.endAllOf(employeeId, firstOfJune.minusDays(1));
        assertThat(store.findBetween(firstOfJune.minusDays(1), firstOfJune.plusYears(1))).containsExactly(endedKitchen);
    }
}
