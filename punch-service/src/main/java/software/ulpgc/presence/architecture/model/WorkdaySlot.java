package software.ulpgc.presence.architecture.model;

import java.time.Instant;
import java.time.LocalDate;

public record WorkdaySlot(LocalDate workdayDate, Instant startsAt, Instant endsAt, Instant exitAt, Instant closeAt) {
}
