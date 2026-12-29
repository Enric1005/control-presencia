package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.ports.PunchStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlPunchStore;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlPunchStoreTest {
    private static final LocalDate day = LocalDate.of(2027, 3, 28);
    private static final Instant startsAt = Instant.parse("2027-03-28T01:30:00Z");
    private static final Instant exitAt = Instant.parse("2027-03-28T09:00:00Z");
    private static final Instant closeAt = Instant.parse("2027-03-28T13:00:00Z");
    private final MySqlDatabase database = TestDatabase.connect();
    private final String employee = UUID.randomUUID().toString();
    private final Punch entry = punch(PunchType.IN, startsAt.plusNanos(123456000), Optional.empty());
    private final Punch exit = punch(PunchType.OUT, exitAt, Optional.empty());
    private PunchStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlPunchStore(database).createTablesIfMissing();
    }

    @AfterEach
    void removePunches() {
        database.update("DELETE FROM open_entries WHERE employee_id = ?", employee);
        database.update("DELETE FROM punches WHERE employee_id = ?", employee);
    }

    @Test
    void recordsTheEntryAndLeavesItOpen() {
        assertThat(store.recordEntry(open(entry))).isTrue();
        assertThat(store.find(entry.id())).contains(entry);
        assertThat(store.findOpenEntry(employee)).contains(open(entry));
    }

    @Test
    void twoSimultaneousEntriesLeaveOnlyOnePunch() throws Exception {
        Punch other = punch(PunchType.IN, startsAt, Optional.empty());
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            List<Future<Boolean>> results = executor.invokeAll(List.of(
                    () -> store.recordEntry(open(entry)), () -> store.recordEntry(open(other))));
            assertThat(List.of(results.get(0).get(), results.get(1).get())).containsExactlyInAnyOrder(true, false);
        }
        assertThat(store.findBetween(employee, day, day)).hasSize(1);
    }

    @Test
    void theExitClosesTheEntryAndOnlyOnce() {
        store.recordEntry(open(entry));

        assertThat(store.recordExit(exit)).isTrue();
        assertThat(store.recordExit(punch(PunchType.OUT, exitAt, Optional.empty()))).isFalse();
        assertThat(store.findOpenEntry(employee)).isEmpty();
        assertThat(store.findBetween(employee, day, day)).containsExactly(entry, exit);
    }

    @Test
    void aPunchIsCorrectedOnceAndTheOriginalStays() {
        store.recordEntry(open(entry));
        Punch correction = punch(PunchType.IN, startsAt, Optional.of(entry.id()));

        assertThat(store.recordCorrection(correction)).isTrue();
        assertThat(store.recordCorrection(punch(PunchType.IN, startsAt, Optional.of(entry.id())))).isFalse();
        assertThat(store.findBetween(employee, day, day)).containsExactly(correction, entry);
    }

    @Test
    void findsTheEntriesWhoseClosingTimeHasArrived() {
        store.recordEntry(open(entry));

        assertThat(store.findEntriesToClose(closeAt.minusSeconds(1))).doesNotContain(open(entry));
        assertThat(store.findEntriesToClose(closeAt)).contains(open(entry));
    }

    @Test
    void findsOnlyTheRequestedDays() {
        store.recordEntry(open(entry));
        assertThat(store.findBetween(employee, day.plusDays(1), day.plusDays(2))).isEmpty();
        assertThat(store.findBetween("missing", day, day)).isEmpty();
        assertThat(store.find("missing")).isEmpty();
    }

    private static OpenEntry open(Punch entry) {
        return new OpenEntry(entry, exitAt, closeAt);
    }

    private Punch punch(PunchType type, Instant at, Optional<String> replacesId) {
        return new Punch(UUID.randomUUID().toString(), employee, day, startsAt, type, at, at, PunchOrigin.MANUAL,
                Optional.of("account"), Optional.of("Se olvidó"), replacesId);
    }
}
