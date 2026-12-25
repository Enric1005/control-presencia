package software.ulpgc.architecture.model.guard;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SavedGuardTest {
    private static final Instant start = Instant.parse("2027-05-01T08:00:00Z");

    @Test
    void hasStartedFromItsFirstInstant() {
        SavedGuard guard = new SavedGuard("1", new Guard("ana", start, start.plusSeconds(3600)));
        assertThat(guard.hasStartedAt(start)).isTrue();
        assertThat(guard.hasStartedAt(start.minusSeconds(1))).isFalse();
    }
}
