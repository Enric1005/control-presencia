package software.ulpgc.presence.architecture.model;

import java.time.Instant;

public record OpenEntry(Punch punch, Instant exitAt, Instant closeAt) {
}
