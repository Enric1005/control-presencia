package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.operations.RetrieveCenterOperation;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveCenterOperationTest {
    private final CenterStore centers = new InMemoryCenterStore();

    @Test
    void returnsTheCenterWithTheGivenId() {
        centers.add(new Center("office", "Oficina", ZoneId.of("Atlantic/Canary"), Optional.empty()));

        assertThat(retrieve("office")).isEqualTo(Operation.Output.ok("office"));
    }

    @Test
    void anUnknownCenterIsNotFound() {
        assertThat(retrieve("missing")).isEqualTo(Operation.Output.notFound(RetrieveCenterOperation.notFoundReason));
    }

    private Operation.Output retrieve(String id) {
        return new RetrieveCenterOperation(centers, new FakeCenterSerializer())
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of()));
    }
}
