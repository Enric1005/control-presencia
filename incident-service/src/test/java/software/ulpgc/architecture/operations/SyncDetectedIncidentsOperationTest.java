package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.DetectedIncidents;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.operations.SyncDetectedIncidentsOperation;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.changeTo;
import static software.ulpgc.architecture.operations.IncidentExamples.day;
import static software.ulpgc.architecture.operations.IncidentExamples.incident;
import static software.ulpgc.architecture.operations.IncidentExamples.justifiedIncident;
import static software.ulpgc.architecture.operations.IncidentExamples.now;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;
import static software.ulpgc.architecture.operations.IncidentExamples.slotStart;

class SyncDetectedIncidentsOperationTest {
    private static final DetectedIncident lateEntry = new DetectedIncident(slotStart, IncidentType.LATE_ENTRY);
    private static final DetectedIncident earlyExit = new DetectedIncident(slotStart, IncidentType.EARLY_EXIT);
    private final IncidentStore store = new InMemoryIncidentStore();
    private final List<Incident> published = new ArrayList<>();
    private final IncidentEvents events = new IncidentEvents(List.of(published::add));

    @Test
    void opensTheDetectedIncidents() {
        assertThat(sync(lateEntry)).isEqualTo(Operation.Output.noContent());

        assertThat(saved()).containsExactly(new Incident("new-incident", "employee-1", day, slotStart, IncidentType.LATE_ENTRY,
                List.of(new IncidentChange(IncidentStatus.PENDING_JUSTIFICATION, Optional.empty(), Optional.empty(), now))));
    }

    @Test
    void repeatingTheSyncChangesNothing() {
        sync(lateEntry, earlyExit);
        List<Incident> before = saved();

        sync(lateEntry, earlyExit);

        assertThat(saved()).isEqualTo(before).hasSize(2);
        assertThat(published).isEqualTo(before);
    }

    @Test
    void aJustifiedIncidentThatIsStillDetectedStaysTheSame() {
        store.add(justifiedIncident());

        sync(lateEntry);

        assertThat(saved()).containsExactly(justifiedIncident());
    }

    @Test
    void anIncidentThatIsNoLongerDetectedIsCancelledOnce() {
        store.add(openIncident());

        sync(earlyExit);
        sync(earlyExit);

        assertThat(statuses()).containsExactly(IncidentStatus.CANCELLED, IncidentStatus.PENDING_JUSTIFICATION);
        assertThat(saved().getFirst().changes()).hasSize(2);
    }

    @Test
    void anAcceptedIncidentThatIsNoLongerDetectedIsCancelled() {
        store.add(justifiedIncident().with(changeTo(IncidentStatus.ACCEPTED)));

        sync();

        assertThat(statuses()).containsExactly(IncidentStatus.CANCELLED);
    }

    @Test
    void aCancelledIncidentIsOpenedAgainWhenItComesBack() {
        store.add(openIncident());

        sync();
        sync(lateEntry);

        assertThat(statuses()).containsExactly(IncidentStatus.PENDING_JUSTIFICATION);
        assertThat(saved().getFirst().changes()).hasSize(3);
        assertThat(published).extracting(Incident::status)
                .containsExactly(IncidentStatus.CANCELLED, IncidentStatus.PENDING_JUSTIFICATION);
    }

    @Test
    void otherDaysAndEmployeesAreNotTouched() {
        store.add(incident("incident-2", "employee-2", day, IncidentType.LATE_ENTRY));
        store.add(incident("incident-3", "employee-1", day.minusDays(1), IncidentType.LATE_ENTRY));

        sync();

        assertThat(store.find("incident-2").orElseThrow().status()).isEqualTo(IncidentStatus.PENDING_JUSTIFICATION);
        assertThat(store.find("incident-3").orElseThrow().status()).isEqualTo(IncidentStatus.PENDING_JUSTIFICATION);
    }

    @Test
    void anotherSyncDoingTheSameAtOnceIsNotAnError() {
        assertThat(sync(Optional.of(dayWith(earlyExit)), new OvertakenIncidentStore(openIncident()))).isEqualTo(Operation.Output.noContent());
        assertThat(published).isEmpty();
    }

    @Test
    void rejectsMissingData() {
        assertThat(sync(Optional.empty(), store)).isEqualTo(Operation.Output.badRequest(SyncDetectedIncidentsOperation.missingReason));
    }

    private Operation.Output sync(DetectedIncident... detected) {
        return sync(Optional.of(dayWith(detected)), store);
    }

    private Operation.Output sync(Optional<DetectedIncidents> detected, IncidentStore store) {
        return new SyncDetectedIncidentsOperation(body -> detected, store, () -> now, () -> "new-incident", events)
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of()));
    }

    private DetectedIncidents dayWith(DetectedIncident... detected) {
        return new DetectedIncidents("employee-1", day, Arrays.asList(detected));
    }

    private List<Incident> saved() {
        return store.findOn("employee-1", day);
    }

    private List<IncidentStatus> statuses() {
        return saved().stream().map(Incident::status).toList();
    }
}
