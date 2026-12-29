package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.WorkdaySlot;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchStore;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RecordPunchOperationTest {
    private static final WorkdaySlot morning = slot("2027-05-03", "2027-05-03T08:00:00Z", "2027-05-03T15:00:00Z");
    private static final WorkdaySlot night = slot("2027-05-08", "2027-05-08T23:00:00Z", "2027-05-09T07:00:00Z");
    private final InMemoryPunchStore store = new InMemoryPunchStore();
    private final List<Punch> announced = new ArrayList<>();
    private List<WorkdaySlot> slots = List.of(morning);

    @Test
    void recordsTheEntryWithTheDataOfItsSlot() {
        Operation.Output output = punch("IN", "2027-05-03T07:55:00Z");

        assertThat(output).isEqualTo(Operation.Output.created("IN ana"));
        assertThat(store.punches()).containsExactly(new Punch("generated", "ana", morning.workdayDate(),
                morning.startsAt(), PunchType.IN, Instant.parse("2027-05-03T07:55:00Z"),
                Instant.parse("2027-05-03T07:55:00Z"), PunchOrigin.WEB,
                Optional.empty(), Optional.empty(), Optional.empty()));
        OpenEntry open = store.findOpenEntry("ana").orElseThrow();
        assertThat(open.exitAt()).isEqualTo(morning.exitAt());
        assertThat(open.closeAt()).isEqualTo(morning.closeAt());
    }

    @Test
    void recordsTheExitAfterTheSlotHasEnded() {
        punch("IN", "2027-05-03T07:55:00Z");

        assertThat(punch("OUT", "2027-05-03T15:10:00Z")).isEqualTo(Operation.Output.created("OUT ana"));
        assertThat(store.punches()).hasSize(2);
        assertThat(store.findOpenEntry("ana")).isEmpty();
    }

    @Test
    void announcesEachPunchItRecords() {
        punch("IN", "2027-05-03T07:55:00Z");
        punch("OUT", "2027-05-03T15:00:00Z");

        assertThat(announced).extracting(Punch::type).containsExactly(PunchType.IN, PunchType.OUT);
        assertThat(announced).isEqualTo(store.punches());
    }

    @Test
    void doesNotAnnounceWhatItDoesNotRecord() {
        punch("OUT", "2027-05-03T08:00:00Z");
        operationOver(new OvertakenStore(Optional.empty()), "2027-05-03T08:00:00Z").execute(input("IN"));

        assertThat(announced).isEmpty();
    }

    @Test
    void theExitOfANightShiftBelongsToTheDayItStarted() {
        slots = List.of(night);
        punch("IN", "2027-05-08T22:50:00Z");
        punch("OUT", "2027-05-09T07:05:00Z");

        Punch exit = store.punches().getLast();
        assertThat(exit.workdayDate()).isEqualTo(LocalDate.of(2027, 5, 8));
        assertThat(exit.slotStart()).isEqualTo(night.startsAt());
    }

    @Test
    void anAccountWithoutEmployeeCannotPunch() {
        Operation.Output output = operationOver(store, "2027-05-03T08:00:00Z")
                .execute(new FakeInput("IN", Map.of(), Map.of(), Map.of()));
        assertThat(output).isEqualTo(Operation.Output.forbidden(RecordPunchOperation.employeeReason));
    }

    @Test
    void theTypeIsRequired() {
        assertThat(punch("", "2027-05-03T08:00:00Z"))
                .isEqualTo(Operation.Output.badRequest(RecordPunchOperation.typeReason));
    }

    @Test
    void cannotEnterTwice() {
        punch("IN", "2027-05-03T07:55:00Z");

        assertThat(punch("IN", "2027-05-03T07:56:00Z"))
                .isEqualTo(Operation.Output.conflict(RecordPunchOperation.alreadyInReason));
        assertThat(store.punches()).hasSize(1);
    }

    @Test
    void cannotEnterWithoutAWorkday() {
        slots = List.of();
        assertThat(punch("IN", "2027-05-03T08:00:00Z"))
                .isEqualTo(Operation.Output.conflict(RecordPunchOperation.noWorkdayReason));
    }

    @Test
    void cannotEnterOutsideTheWindow() {
        assertThat(punch("IN", "2027-05-03T06:30:00Z"))
                .isEqualTo(Operation.Output.conflict(RecordPunchOperation.outsideReason));
        assertThat(store.punches()).isEmpty();
    }

    @Test
    void cannotLeaveWithoutHavingEntered() {
        assertThat(punch("OUT", "2027-05-03T15:00:00Z"))
                .isEqualTo(Operation.Output.conflict(RecordPunchOperation.notInReason));
    }

    @Test
    void anotherRequestRecordingTheEntryFirstIsAConflict() {
        assertThat(operationOver(new OvertakenStore(Optional.empty()), "2027-05-03T08:00:00Z").execute(input("IN")))
                .isEqualTo(Operation.Output.conflict(RecordPunchOperation.alreadyInReason));
    }

    @Test
    void anotherRequestRecordingTheExitFirstIsAConflict() {
        punch("IN", "2027-05-03T08:00:00Z");
        PunchStore overtaken = new OvertakenStore(store.findOpenEntry("ana"));

        assertThat(operationOver(overtaken, "2027-05-03T15:00:00Z").execute(input("OUT")))
                .isEqualTo(Operation.Output.conflict(RecordPunchOperation.notInReason));
    }

    private Operation.Output punch(String type, String now) {
        return operationOver(store, now).execute(input(type));
    }

    private RecordPunchOperation operationOver(PunchStore punches, String now) {
        return new RecordPunchOperation(RecordPunchOperationTest::typeNamed, punches, (employeeId, at) -> slots,
                () -> Instant.parse(now), () -> "generated", new FakePunchSerializer(), new PunchEvents(List.of(announced::add)));
    }

    private static Optional<PunchType> typeNamed(String body) {
        return Arrays.stream(PunchType.values()).filter(type -> type.name().equals(body)).findFirst();
    }

    private static FakeInput input(String type) {
        return new FakeInput(type, Map.of(), Map.of(), Map.of("X-Employee-Id", "ana"));
    }

    private static WorkdaySlot slot(String date, String start, String end) {
        Instant endsAt = Instant.parse(end);
        return new WorkdaySlot(LocalDate.parse(date), Instant.parse(start), endsAt, endsAt, endsAt.plusSeconds(14400));
    }

    private record OvertakenStore(Optional<OpenEntry> openEntry) implements PunchStore {
        @Override
        public Optional<OpenEntry> findOpenEntry(String employeeId) {
            return openEntry;
        }

        @Override
        public boolean recordEntry(OpenEntry entry) {
            return false;
        }

        @Override
        public boolean recordExit(Punch exit) {
            return false;
        }

        @Override
        public Optional<Punch> find(String id) {
            return Optional.empty();
        }

        @Override
        public List<Punch> findBetween(String employeeId, LocalDate from, LocalDate to) {
            return List.of();
        }

        @Override
        public boolean recordCorrection(Punch correction) {
            return false;
        }

        @Override
        public List<OpenEntry> findEntriesToClose(Instant now) {
            return List.of();
        }
    }
}
