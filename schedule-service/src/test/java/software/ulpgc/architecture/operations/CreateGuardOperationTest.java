package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.GuardRequest;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.operations.CreateGuardOperation;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateGuardOperationTest {
    private static final Instant start = Instant.parse("2027-05-01T08:00:00Z");
    private static final Duration day = Duration.ofHours(24);
    private final GuardStore guards = new InMemoryGuardStore();

    @Test
    void aManagerCreatesAGuard() {
        assertThat(create(guard("ana", start, day))).isEqualTo(Operation.Output.created("new"));
        assertThat(guards.findAll()).containsExactly(new SavedGuard("new", new Guard("ana", start, start.plus(day))));
    }

    @Test
    void twoGuardsOfTheSameEmployeeCannotOverlap() {
        guards.add(new SavedGuard("first", new Guard("ana", start, start.plus(day))));

        assertThat(create(guard("ana", start.plus(day).minusSeconds(60), day)))
                .isEqualTo(Operation.Output.conflict(CreateGuardOperation.overlapReason));
        assertThat(create(guard("ana", start.plus(day), day))).isEqualTo(Operation.Output.created("new"));
    }

    @Test
    void guardsOfDifferentEmployeesCanOverlap() {
        guards.add(new SavedGuard("other", new Guard("luis", start, start.plus(day))));

        assertThat(create(guard("ana", start, day))).isEqualTo(Operation.Output.created("new"));
    }

    @Test
    void rejectsAnEmployeeAskingMissingDataOrAnUnknownEmployee() {
        assertRejected(create(Optional.of(guard("ana", start, day)), "EMPLOYEE"), Operation.Output.forbidden(CreateGuardOperation.managerReason));
        assertRejected(create(Optional.empty(), "MANAGER"), Operation.Output.badRequest(CreateGuardOperation.missingReason));
        assertRejected(create(guard("missing", start, day)), Operation.Output.notFound(CreateGuardOperation.employeeReason));
    }

    @Test
    void rejectsAGuardThatDoesNotAdvanceOrIsTooLong() {
        assertRejected(create(guard("ana", start, Duration.ZERO)), Operation.Output.badRequest(Guard.endBeforeStartReason));
        assertRejected(create(guard("ana", start, day.plusMinutes(1))), Operation.Output.badRequest(Guard.tooLongReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(guards.findAll()).isEmpty();
    }

    private static GuardRequest guard(String employeeId, Instant startsAt, Duration duration) {
        return new GuardRequest(employeeId, startsAt, startsAt.plus(duration));
    }

    private Operation.Output create(GuardRequest request) {
        return create(Optional.of(request), "MANAGER");
    }

    private Operation.Output create(Optional<GuardRequest> request, String role) {
        return new CreateGuardOperation(body -> request, new FakeEmployeeDirectory("ana", "bar"), guards, () -> "new", new FakeGuardSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
