package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.ManualPunchRequest;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.WorkdaySlot;
import software.ulpgc.presence.architecture.operations.RecordManualPunchOperation;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RecordManualPunchOperationTest {
    private static final Instant now = Instant.parse("2027-05-03T18:00:00Z");
    private static final Instant startsAt = Instant.parse("2027-05-03T08:00:00Z");
    private static final Instant endsAt = Instant.parse("2027-05-03T15:00:00Z");
    private static final Map<String, String> manager = Map.of("X-Role", "MANAGER", "X-Account-Id", "account");
    private static final WorkdaySlot slot = new WorkdaySlot(LocalDate.of(2027, 5, 3), startsAt, endsAt, endsAt, now);
    private final InMemoryPunchStore store = new InMemoryPunchStore();
    private final List<Punch> announced = new ArrayList<>();
    private List<WorkdaySlot> slots = List.of(slot);

    @Test
    void recordsAForgottenEntryAndItsExit() {
        assertThat(record(PunchType.IN, startsAt, manager).status()).isEqualTo(201);
        assertThat(record(PunchType.OUT, endsAt, manager).status()).isEqualTo(201);

        assertThat(store.punches()).containsExactly(manual(PunchType.IN, startsAt), manual(PunchType.OUT, endsAt));
        assertThat(announced).isEqualTo(store.punches());
        assertThat(store.findOpenEntry("ana")).isEmpty();
    }

    @Test
    void onlyAManagerRecordsPunchesOfOthers() {
        assertThat(record(PunchType.IN, startsAt, Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "luis")))
                .isEqualTo(Operation.Output.forbidden(RecordManualPunchOperation.managerReason));
    }

    @Test
    void nobodyRecordsTheirOwn() {
        assertThat(record(PunchType.IN, startsAt, Map.of("X-Role", "MANAGER", "X-Employee-Id", "ana")))
                .isEqualTo(Operation.Output.forbidden(RecordManualPunchOperation.ownReason));
    }

    @Test
    void theDataIsRequired() {
        assertThat(execute(Optional.empty(), manager))
                .isEqualTo(Operation.Output.badRequest(RecordManualPunchOperation.missingReason));
    }

    @Test
    void theTimeCannotBeInTheFuture() {
        assertThat(record(PunchType.IN, now.plusSeconds(1), manager))
                .isEqualTo(Operation.Output.badRequest(RecordManualPunchOperation.futureReason));
    }

    @Test
    void cannotEnterTwice() {
        record(PunchType.IN, startsAt, manager);
        assertThat(record(PunchType.IN, startsAt.plusSeconds(60), manager))
                .isEqualTo(Operation.Output.conflict(RecordManualPunchOperation.alreadyInReason));
    }

    @Test
    void theEntryNeedsAWorkdayAndItsWindow() {
        assertThat(record(PunchType.IN, endsAt, manager))
                .isEqualTo(Operation.Output.conflict(RecordManualPunchOperation.outsideReason));
        slots = List.of();
        assertThat(record(PunchType.IN, startsAt, manager))
                .isEqualTo(Operation.Output.conflict(RecordManualPunchOperation.noWorkdayReason));
    }

    @Test
    void theExitNeedsAnEarlierEntry() {
        assertThat(record(PunchType.OUT, endsAt, manager))
                .isEqualTo(Operation.Output.conflict(RecordManualPunchOperation.notInReason));
        record(PunchType.IN, startsAt, manager);
        assertThat(record(PunchType.OUT, startsAt.minusSeconds(1), manager))
                .isEqualTo(Operation.Output.badRequest(RecordManualPunchOperation.exitBeforeEntryReason));
    }

    private static Punch manual(PunchType type, Instant at) {
        return new Punch("manual", "ana", slot.workdayDate(), startsAt, type, at, now, PunchOrigin.MANUAL,
                Optional.of("account"), Optional.of("Se olvidó"), Optional.empty());
    }

    private Operation.Output record(PunchType type, Instant at, Map<String, String> headers) {
        return execute(Optional.of(new ManualPunchRequest("ana", type, at, "Se olvidó")), headers);
    }

    private Operation.Output execute(Optional<ManualPunchRequest> request, Map<String, String> headers) {
        return new RecordManualPunchOperation(body -> request, store, (employeeId, at) -> slots, () -> now,
                () -> "manual", new FakePunchSerializer(), new PunchEvents(List.of(announced::add))).execute(new FakeInput("", Map.of(), Map.of(), headers));
    }
}
