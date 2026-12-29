package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class IncidentTest {
    private static final String nine = "2027-05-03T08:00:00Z";
    private static final IncidentChange opened = changeTo(IncidentStatus.PENDING_JUSTIFICATION);
    private static final IncidentChange justified = changeTo(IncidentStatus.PENDING_REVIEW);

    @Test
    void theStatusIsTheOneOfTheLastChange() {
        assertThat(incidentWith(List.of(opened)).status()).isEqualTo(IncidentStatus.PENDING_JUSTIFICATION);
        assertThat(incidentWith(List.of(opened, justified)).status()).isEqualTo(IncidentStatus.PENDING_REVIEW);
    }

    @Test
    void theLastChangeDecidesWhatCanHappenNext() {
        assertThat(incidentWith(List.of(opened)).canBecome(IncidentStatus.ACCEPTED)).isFalse();
        assertThat(incidentWith(List.of(opened, justified)).canBecome(IncidentStatus.ACCEPTED)).isTrue();
    }

    @Test
    void aChangeCreatesAnotherIncidentAndKeepsTheOriginal() {
        Incident incident = incidentWith(List.of(opened));

        assertThat(incident.with(justified)).isEqualTo(incidentWith(List.of(opened, justified)));
        assertThat(incident.changes()).containsExactly(opened);
    }

    @Test
    void theChangesCannotBeAlteredFromOutside() {
        List<IncidentChange> changes = new ArrayList<>(List.of(opened));
        Incident incident = incidentWith(changes);

        changes.add(justified);

        assertThat(incident.changes()).containsExactly(opened);
    }

    @Test
    void matchesADetectionOfTheSameSlotAndType() {
        Incident incident = incidentWith(List.of(opened));

        assertThat(incident.matches(new DetectedIncident(Instant.parse(nine), IncidentType.LATE_ENTRY))).isTrue();
        assertThat(incident.matches(new DetectedIncident(Instant.parse(nine), IncidentType.EARLY_EXIT))).isFalse();
        assertThat(incident.matches(new DetectedIncident(Instant.parse("2027-05-03T15:00:00Z"), IncidentType.LATE_ENTRY))).isFalse();
    }

    private static IncidentChange changeTo(IncidentStatus status) {
        return new IncidentChange(status, Optional.empty(), Optional.empty(), Instant.parse("2027-05-03T08:20:00Z"));
    }

    private static Incident incidentWith(List<IncidentChange> changes) {
        return new Incident("incident-1", "employee-1", LocalDate.of(2027, 5, 3), Instant.parse(nine), IncidentType.LATE_ENTRY, changes);
    }
}
