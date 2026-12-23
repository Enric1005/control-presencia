package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.model.CenterRequest;
import software.ulpgc.presence.architecture.operations.CreateCenterOperation;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateCenterOperationTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private static final Optional<LocalTime> closingTime = Optional.of(LocalTime.of(16, 0));
    private final CenterStore centers = new InMemoryCenterStore();

    @Test
    void aManagerCreatesACenter() {
        Operation.Output output = create(requestNamed("Oficina"), Map.of("X-Role", "MANAGER"));

        assertThat(output).isEqualTo(Operation.Output.created("center-1"));
        assertThat(centers.findAll()).containsExactly(new Center("center-1", "Oficina", canary, closingTime));
    }

    @Test
    void anEmployeeCannotCreateACenterEvenWithAWrongRequest() {
        assertRejected(create(Optional.empty(), Map.of("X-Role", "EMPLOYEE")), Operation.Output.forbidden(CreateCenterOperation.managerReason));
    }

    @Test
    void aCallerWithoutRoleCannotCreateACenter() {
        assertRejected(create(requestNamed("Oficina"), Map.of()), Operation.Output.forbidden(CreateCenterOperation.managerReason));
    }

    @Test
    void rejectsARequestThatIsNotUnderstood() {
        assertRejected(create(Optional.empty(), Map.of("X-Role", "MANAGER")), Operation.Output.badRequest(CreateCenterOperation.missingReason));
    }

    @Test
    void rejectsAnInvalidName() {
        assertRejected(create(requestNamed(" "), Map.of("X-Role", "MANAGER")), Operation.Output.badRequest(CreateCenterOperation.nameReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(centers.findAll()).isEmpty();
    }

    private Operation.Output create(Optional<CenterRequest> request, Map<String, String> headers) {
        return new CreateCenterOperation(body -> request, centers, () -> "center-1", new FakeCenterSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), headers));
    }

    private Optional<CenterRequest> requestNamed(String name) {
        return Optional.of(new CenterRequest(name, canary, closingTime));
    }
}
