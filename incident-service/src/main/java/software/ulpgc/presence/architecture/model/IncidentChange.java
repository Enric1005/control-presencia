package software.ulpgc.presence.architecture.model;

import java.time.Instant;
import java.util.Optional;

public record IncidentChange(IncidentStatus status, Optional<String> authorId, Optional<String> text, Instant at) {
}
