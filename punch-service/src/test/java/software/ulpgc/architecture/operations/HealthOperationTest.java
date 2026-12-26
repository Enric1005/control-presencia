package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class HealthOperationTest {

    @Test
    void answersThatTheServiceIsUp() {
        assertThat(new HealthOperation().execute(FakeInput.empty())).isEqualTo(Operation.Output.ok(HealthOperation.healthy));
    }

    @Test
    void anOkOutputIsSuccessful() {
        assertThat(Operation.Output.ok(HealthOperation.healthy).isSuccessful()).isTrue();
    }
}
