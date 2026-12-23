package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.operations.ListCentersOperation;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ListCentersOperationTest {
    private final CenterStore centers = new InMemoryCenterStore();
    private final Operation operation = new ListCentersOperation(centers, new FakeCenterSerializer());

    @Test
    void returnsAllTheCenters() {
        centers.add(centerWith("office"));
        centers.add(centerWith("hospital"));

        assertThat(operation.execute(FakeInput.empty())).isEqualTo(Operation.Output.ok("office,hospital"));
    }

    @Test
    void noCentersIsNotAnError() {
        assertThat(operation.execute(FakeInput.empty())).isEqualTo(Operation.Output.ok(""));
    }

    private Center centerWith(String id) {
        return new Center(id, "Centro", ZoneId.of("Atlantic/Canary"), Optional.empty());
    }
}
