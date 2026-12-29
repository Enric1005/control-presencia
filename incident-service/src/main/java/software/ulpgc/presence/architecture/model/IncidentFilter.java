package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record IncidentFilter(Optional<String> employeeId, Optional<IncidentStatus> status, Optional<IncidentType> type,
                             Optional<LocalDate> from, Optional<LocalDate> to) {
}
