package software.ulpgc.presence.architecture.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record Incident(String id, String employeeId, LocalDate workdayDate, Instant slotStart, IncidentType type,
                       List<IncidentChange> changes) {

    public Incident {
        changes = List.copyOf(changes);
    }

    public IncidentStatus status() {
        return changes.getLast().status();
    }

    public boolean canBecome(IncidentStatus next){
        return status().canBecome(next);
    }

    public Incident with(IncidentChange change) {
        List<IncidentChange> updated = new ArrayList<>(changes);
        updated.add(change);
        return new Incident(id, employeeId, workdayDate, slotStart, type, updated);
    }

    public boolean matches(DetectedIncident detect){
        return slotStart.equals(detect.slotStart()) && type == detect.type();
    }
}
