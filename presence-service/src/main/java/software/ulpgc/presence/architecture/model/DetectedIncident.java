package software.ulpgc.presence.architecture.model;

import java.time.Instant;

public record DetectedIncident(Instant slotStart, IncidentType type) {
}
