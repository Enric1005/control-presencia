package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.operations.CloseForgottenEntriesOperation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CloseForgottenEntriesOperationTest {
    private static final LocalDate monday = LocalDate.of(2027, 5, 3);
    private static final Instant startsAt = Instant.parse("2027-05-03T08:00:00Z");
    private static final Instant enteredAt = Instant.parse("2027-05-03T07:55:00Z");
    private static final Instant exitAt = Instant.parse("2027-05-03T15:00:00Z");
    private static final Instant closeAt = Instant.parse("2027-05-03T19:00:00Z");
    private final InMemoryPunchStore store = new InMemoryPunchStore();

    @Test
    void doesNothingBeforeTheClosingTime() {
        enter("ana", closeAt);
        closeEntriesAt(closeAt.minusSeconds(1));

        assertThat(store.punches()).hasSize(1);
        assertThat(store.findOpenEntry("ana")).isPresent();
    }

    @Test
    void recordsTheExitAtTheExpectedTimeAndNotNow() {
        enter("ana", closeAt);
        closeEntriesAt(closeAt);

        assertThat(store.punches().getLast()).isEqualTo(new Punch("exit", "ana", monday, startsAt, PunchType.OUT,
                exitAt, closeAt, PunchOrigin.AUTOMATIC, Optional.empty(), Optional.empty(), Optional.empty()));
        assertThat(store.findOpenEntry("ana")).isEmpty();
    }

    @Test
    void runningTwiceRecordsOnlyOneExit() {
        enter("ana", closeAt);
        closeEntriesAt(closeAt);
        closeEntriesAt(closeAt.plusSeconds(60));

        assertThat(store.punches()).hasSize(2);
    }

    @Test
    void closesEveryForgottenEntryAndLeavesTheOthersOpen() {
        enter("ana", closeAt);
        enter("luis", closeAt);
        enter("marta", closeAt.plusSeconds(1));
        closeEntriesAt(closeAt);

        assertThat(store.punches()).filteredOn(punch -> punch.type() == PunchType.OUT)
                .extracting(Punch::employeeId).containsExactlyInAnyOrder("ana", "luis");
        assertThat(store.findOpenEntry("marta")).isPresent();
    }

    private void closeEntriesAt(Instant now) {
        new CloseForgottenEntriesOperation(store, () -> now, () -> "exit").execute();
    }

    private void enter(String employeeId, Instant closeAt) {
        Punch entry = new Punch("entry", employeeId, monday, startsAt, PunchType.IN, enteredAt, enteredAt,
                PunchOrigin.WEB, Optional.empty(), Optional.empty(), Optional.empty());
        store.recordEntry(new OpenEntry(entry, exitAt, closeAt));
    }
}
