package software.ulpgc.presence.architecture.model;

import java.util.Optional;

public record ReviewRequest(IncidentStatus decision, Optional<String> comment) {
}
