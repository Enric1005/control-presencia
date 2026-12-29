package software.ulpgc.presence.architecture.model;

import java.time.Instant;

public record CorrectionRequest(Instant at, String reason) {
}
