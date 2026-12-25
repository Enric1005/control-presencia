package software.ulpgc.architecture.model.guard;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.GuardRequest;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class GuardRequestTest {
    private static final Instant start = Instant.parse("2027-05-01T08:00:00Z");

    @Test
    void mustEndAfterStarting() {
        assertThat(lasting(Duration.ofMinutes(1)).endsAfterStarting()).isTrue();
        assertThat(lasting(Duration.ZERO).endsAfterStarting()).isFalse();
    }

    @Test
    void canLast24HoursButNotAMinuteMore() {
        assertThat(lasting(Duration.ofHours(24)).isTooLong()).isFalse();
        assertThat(lasting(Duration.ofHours(24).plusMinutes(1)).isTooLong()).isTrue();
    }

    @Test
    void becomesAGuard() {
        assertThat(lasting(Duration.ofHours(24)).toGuard()).isEqualTo(new Guard("ana", start, start.plus(Duration.ofHours(24))));
    }

    private static GuardRequest lasting(Duration duration) {
        return new GuardRequest("ana", start, start.plus(duration));
    }
}
