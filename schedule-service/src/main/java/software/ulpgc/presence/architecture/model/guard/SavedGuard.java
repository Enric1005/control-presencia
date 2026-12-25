package software.ulpgc.presence.architecture.model.guard;

import java.time.Instant;

public record SavedGuard(String id, Guard guard) {

    public boolean hasStartedAt(Instant now) {
        return !guard.startsAt().isAfter(now);
    }
}
