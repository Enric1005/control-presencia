package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.operations.JustifyIncidentOperation;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.justifiedIncident;
import static software.ulpgc.architecture.operations.IncidentExamples.now;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;

class JustifyIncidentOperationTest {
    private static final Optional<String> reason = Optional.of("Se averió el autobús");
    private final IncidentStore store = new InMemoryIncidentStore();
    private final List<Incident> published = new ArrayList<>();
    private final IncidentEvents events = new IncidentEvents(List.of(published::add));

    @Test
    void theEmployeeJustifiesAnIncident() {
        store.add(openIncident());

        assertThat(justify(reason, "employee-1")).isEqualTo(Operation.Output.ok("incident-1:PENDING_REVIEW"));
        assertThat(saved().changes().getLast())
                .isEqualTo(new IncidentChange(IncidentStatus.PENDING_REVIEW, Optional.of("account-1"), reason, now));
        assertThat(published).containsExactly(saved());
    }

    @Test
    void theReasonIsRequired() {
        store.add(openIncident());

        assertThat(justify(Optional.empty(), "employee-1")).isEqualTo(Operation.Output.badRequest(JustifyIncidentOperation.missingReason));
        assertThat(saved()).isEqualTo(openIncident());
    }

    @Test
    void anUnknownIncidentIsNotFound() {
        assertThat(justify(reason, "employee-1")).isEqualTo(Operation.Output.notFound(JustifyIncidentOperation.unknownReason));
    }

    @Test
    void nobodyJustifiesTheIncidentsOfOthers() {
        store.add(openIncident());

        assertThat(justify(reason, "employee-2")).isEqualTo(Operation.Output.forbidden(JustifyIncidentOperation.othersReason));
        assertThat(saved()).isEqualTo(openIncident());
    }

    @Test
    void anIncidentIsJustifiedOnlyOnce() {
        store.add(justifiedIncident());

        assertThat(justify(reason, "employee-1")).isEqualTo(Operation.Output.conflict(JustifyIncidentOperation.statusReason));
        assertThat(saved()).isEqualTo(justifiedIncident());
    }

    @Test
    void warnsWhenTheIncidentChangedMeanwhile() {
        assertThat(justify(reason, "employee-1", new OvertakenIncidentStore(openIncident())))
                .isEqualTo(Operation.Output.conflict(JustifyIncidentOperation.changedReason));
        assertThat(published).isEmpty();
    }

    private Incident saved() {
        return store.find("incident-1").orElseThrow();
    }

    private Operation.Output justify(Optional<String> text, String employeeId) {
        return justify(text, employeeId, store);
    }

    private Operation.Output justify(Optional<String> text, String employeeId, IncidentStore store) {
        return new JustifyIncidentOperation(body -> text, store, () -> now, new FakeIncidentSerializer(), events)
                .execute(new FakeInput("", Map.of("id", "incident-1"), Map.of(),
                        Map.of("X-Role", "EMPLOYEE", "X-Account-Id", "account-1", "X-Employee-Id", employeeId)));
    }
}
