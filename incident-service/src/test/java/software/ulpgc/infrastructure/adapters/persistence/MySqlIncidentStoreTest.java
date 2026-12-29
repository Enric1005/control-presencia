package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlIncidentStore;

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
class MySqlIncidentStoreTest {
    private static final LocalDate day = LocalDate.of(2027, 3, 28);
    private static final Instant startsAt = Instant.parse("2027-03-28T01:30:00Z");
    private static final Instant at = Instant.parse("2027-03-28T10:00:00.123456Z");
    private final MySqlDatabase database = TestDatabase.connect();
    private final String employee = UUID.randomUUID().toString();
    private final Incident late = incident(day, IncidentType.LATE_ENTRY);
    private final Incident justified = late.with(change(IncidentStatus.PENDING_REVIEW, "Se averió el autobús"));
    private IncidentStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlIncidentStore(database).createTablesIfMissing();
    }

    @AfterEach
    void removeIncidents() {
        database.update("DELETE c FROM incident_changes c JOIN incidents i USING (incident_id) WHERE i.employee_id = ?", employee);
        database.update("DELETE FROM incidents WHERE employee_id = ?", employee);
    }

    @Test
    void keepsTheWholeHistoryInOrder() {
        Incident reviewed = justified.with(change(IncidentStatus.ACCEPTED, "De acuerdo"));

        assertThat(store.add(late)).isTrue();
        assertThat(store.update(justified)).isTrue();
        assertThat(store.update(reviewed)).isTrue();

        assertThat(store.find(late.id())).contains(reviewed);
    }

    @Test
    void theSameIncidentIsNotAddedTwice() {
        store.add(late);

        assertThat(store.add(incident(day, IncidentType.LATE_ENTRY))).isFalse();
        assertThat(store.findOn(employee, day)).containsExactly(late);
    }

    @Test
    void twoSimultaneousReviewsLeaveOnlyOne() throws Exception {
        store.add(late);
        store.update(justified);
        Incident accepted = justified.with(change(IncidentStatus.ACCEPTED, "Sí"));
        Incident rejected = justified.with(change(IncidentStatus.REJECTED, "No"));

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            List<Future<Boolean>> results = executor.invokeAll(List.of(() -> store.update(accepted), () -> store.update(rejected)));
            assertThat(List.of(results.get(0).get(), results.get(1).get())).containsExactlyInAnyOrder(true, false);
        }
        assertThat(store.find(late.id()).orElseThrow()).isIn(accepted, rejected);
    }

    @Test
    void findsTheIncidentsOfOneDay() {
        Incident early = incident(day, IncidentType.EARLY_EXIT);
        store.add(late);
        store.update(justified);
        store.add(early);
        store.add(incident(day.plusDays(1), IncidentType.ABSENCE));

        assertThat(store.findOn(employee, day)).containsExactly(early, justified);
        assertThat(store.findOn("missing", day)).isEmpty();
        assertThat(store.find("missing")).isEmpty();
    }

    @Test
    void appliesOnlyTheRequestedFilters() {
        Incident absence = incident(day.plusDays(1), IncidentType.ABSENCE);
        store.add(late);
        store.update(justified);
        store.add(absence);

        assertThat(find(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty())).containsExactly(justified, absence);
        assertThat(find(Optional.of(IncidentStatus.PENDING_REVIEW), Optional.empty(), Optional.empty(), Optional.empty())).containsExactly(justified);
        assertThat(find(Optional.empty(), Optional.of(IncidentType.ABSENCE), Optional.empty(), Optional.empty())).containsExactly(absence);
        assertThat(find(Optional.empty(), Optional.empty(), Optional.of(day.plusDays(1)), Optional.empty())).containsExactly(absence);
        assertThat(find(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(day))).containsExactly(justified);
    }

    @Test
    void withoutFiltersFindsTheIncidentsOfEveryone() {
        store.add(late);

        assertThat(store.findAll(new IncidentFilter(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty())))
                .contains(late);
    }

    private List<Incident> find(Optional<IncidentStatus> status, Optional<IncidentType> type, Optional<LocalDate> from, Optional<LocalDate> to) {
        return store.findAll(new IncidentFilter(Optional.of(employee), status, type, from, to));
    }

    private Incident incident(LocalDate workdayDate, IncidentType type) {
        return new Incident(UUID.randomUUID().toString(), employee, workdayDate, startsAt, type,
                List.of(new IncidentChange(IncidentStatus.PENDING_JUSTIFICATION, Optional.empty(), Optional.empty(), at)));
    }

    private static IncidentChange change(IncidentStatus status, String text) {
        return new IncidentChange(status, Optional.of("account"), Optional.of(text), at);
    }
}
