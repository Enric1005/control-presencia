package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.PunchListener;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PunchEventsTest {
    private static final Instant at = Instant.parse("2027-05-03T08:00:00Z");
    private static final Punch punch = new Punch("entry", "ana", LocalDate.of(2027, 5, 3), at, PunchType.IN, at, at,
            PunchOrigin.WEB, Optional.empty(), Optional.empty(), Optional.empty());
    private final List<Punch> first = new ArrayList<>();
    private final List<Punch> second = new ArrayList<>();

    @Test
    void tellsEveryListener() {
        new PunchEvents(List.of(first::add, second::add)).publish(punch);

        assertThat(first).containsExactly(punch);
        assertThat(second).containsExactly(punch);
    }

    @Test
    void aListenerThatFailsDoesNotStopTheOthers() {
        PunchListener failing = received -> {
            throw new IllegalStateException("Test failure");
        };
        new PunchEvents(List.of(failing, second::add)).publish(punch);

        assertThat(second).containsExactly(punch);
    }

    @Test
    void withoutListenersNothingHappens() {
        new PunchEvents(List.of()).publish(punch);
    }
}
