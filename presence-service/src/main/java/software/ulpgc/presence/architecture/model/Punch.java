package software.ulpgc.presence.architecture.model;

import java.time.Instant;

public record Punch(Instant slotStart, PunchType type, Instant at, PunchOrigin origin) {
}
