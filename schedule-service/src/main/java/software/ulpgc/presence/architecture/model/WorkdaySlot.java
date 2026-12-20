package software.ulpgc.presence.architecture.model;

import java.time.Instant;

public record WorkdaySlot(Instant startsAt, Instant endsAt, Instant exitAt, Instant closeAt) {
}
