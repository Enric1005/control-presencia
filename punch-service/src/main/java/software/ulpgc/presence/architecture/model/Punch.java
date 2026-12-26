package software.ulpgc.presence.architecture.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public record Punch(String id, String employeeId, LocalDate workdayDate, Instant slotStart, PunchType type, Instant at,
                    Instant recordedAt, PunchOrigin origin, Optional<String> authorId, Optional<String> reason,
                    Optional<String> replacesId) {
}
