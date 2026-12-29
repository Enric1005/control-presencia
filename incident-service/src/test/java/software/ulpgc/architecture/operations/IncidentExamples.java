package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class IncidentExamples {
    public static final LocalDate day = LocalDate.of(2027, 5, 3);
    public static final Instant slotStart = Instant.parse("2027-05-03T08:00:00Z");
    public static final Instant now = Instant.parse("2027-05-03T10:00:00Z");

    private IncidentExamples() {
    }

    public static Incident openIncident() {
        return incident("incident-1", "employee-1", day, IncidentType.LATE_ENTRY);
    }

    public static Incident justifiedIncident() {
        return openIncident().with(changeTo(IncidentStatus.PENDING_REVIEW));
    }

    public static Incident incident(String id, String employeeId, LocalDate workdayDate, IncidentType type) {
        return new Incident(id, employeeId, workdayDate, slotStart, type, List.of(changeTo(IncidentStatus.PENDING_JUSTIFICATION)));
    }

    public static IncidentChange changeTo(IncidentStatus status) {
        return new IncidentChange(status, Optional.empty(), Optional.empty(), slotStart);
    }
}
