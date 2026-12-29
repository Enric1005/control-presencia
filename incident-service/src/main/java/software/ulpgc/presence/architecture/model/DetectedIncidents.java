package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;
import java.util.List;

public record DetectedIncidents(String employeeId, LocalDate workdayDate, List<DetectedIncident> incidents) {

    public DetectedIncidents {
        incidents = List.copyOf(incidents);
    }
}
