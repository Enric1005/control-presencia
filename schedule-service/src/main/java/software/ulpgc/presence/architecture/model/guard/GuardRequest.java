package software.ulpgc.presence.architecture.model.guard;

import java.time.Duration;
import java.time.Instant;

public record GuardRequest(String employeeId, Instant startsAt, Instant endsAt) {

    public boolean endsAfterStarting() {
        return endsAt.isAfter(startsAt);
    }

    public boolean isTooLong() {
        return Duration.between(startsAt, endsAt).compareTo(Guard.maxDuration) > 0;
    }

    public Guard toGuard() {
        return new Guard(employeeId, startsAt, endsAt);
    }
}
