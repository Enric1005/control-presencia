package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.IncidentListener;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;

class IncidentEventsTest {
    private final List<Incident> first = new ArrayList<>();
    private final List<Incident> second = new ArrayList<>();

    @Test
    void tellsEveryListener() {
        new IncidentEvents(List.of(first::add, second::add)).publish(openIncident());

        assertThat(first).containsExactly(openIncident());
        assertThat(second).containsExactly(openIncident());
    }

    @Test
    void aListenerThatFailsDoesNotStopTheOthers() {
        IncidentListener failing = received -> {
            throw new IllegalStateException("Test failure");
        };
        new IncidentEvents(List.of(failing, second::add)).publish(openIncident());

        assertThat(second).containsExactly(openIncident());
    }
}
