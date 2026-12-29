package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.DetectedIncidents;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.DetectedIncidentsDeserializer;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class SyncDetectedIncidentsOperation implements Operation {
    public static final String missingReason = "Faltan el empleado, el día o las incidencias";
    private final DetectedIncidentsDeserializer deserializer;
    private final IncidentStore store;
    private final Clock clock;
    private final IdGenerator ids;

    public SyncDetectedIncidentsOperation(DetectedIncidentsDeserializer deserializer, IncidentStore store, Clock clock, IdGenerator ids) {
        this.deserializer = deserializer;
        this.store = store;
        this.clock = clock;
        this.ids = ids;
    }

    @Override
    public Output execute(Input input) {
        Optional<DetectedIncidents> day = deserializer.deserialize(input.body());
        if (day.isEmpty()) return Output.badRequest(missingReason);
        List<Incident> saved = store.findOn(day.get().employeeId(), day.get().workdayDate());
        openDetected(day.get(), saved);
        cancelMissing(day.get(), saved);
        return Output.noContent();
    }

    private void openDetected(DetectedIncidents day, List<Incident> saved) {
        for (DetectedIncident detected : day.incidents()) {
            open(detected, day, saved);
        }
    }

    private void open(DetectedIncident detected, DetectedIncidents day, List<Incident> saved) {
        Optional<Incident> existing = saved.stream().filter(incident -> incident.matches(detected)).findFirst();
        if (existing.isPresent()) moveTo(IncidentStatus.PENDING_JUSTIFICATION, existing.get());
        else store.add(incidentOf(detected, day));
    }

    private Incident incidentOf(DetectedIncident detected, DetectedIncidents day) {
        return new Incident(ids.generate(), day.employeeId(), day.workdayDate(), detected.slotStart(), detected.type(),
                List.of(changeTo(IncidentStatus.PENDING_JUSTIFICATION)));
    }

    private void cancelMissing(DetectedIncidents day, List<Incident> saved) {
        for (Incident incident : saved) {
            if (day.incidents().stream().noneMatch(incident::matches)) moveTo(IncidentStatus.CANCELLED, incident);
        }
    }

    private void moveTo(IncidentStatus status, Incident incident) {
        if (!incident.canBecome(status)) return;
        store.update(incident.with(changeTo(status)));
    }

    private IncidentChange changeTo(IncidentStatus status) {
        return new IncidentChange(status, Optional.empty(), Optional.empty(), clock.now());
    }
}
