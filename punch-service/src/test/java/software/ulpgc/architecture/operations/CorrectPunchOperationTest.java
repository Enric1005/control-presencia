package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.CorrectionRequest;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.operations.CorrectPunchOperation;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectPunchOperationTest {
    private static final Instant now = Instant.parse("2027-05-03T18:00:00Z");
    private static final Map<String, String> manager = Map.of("X-Role", "MANAGER", "X-Account-Id", "account");
    private static final Punch original = new Punch("original", "ana", LocalDate.of(2027, 5, 3),
            Instant.parse("2027-05-03T08:00:00Z"), PunchType.IN, Instant.parse("2027-05-03T08:30:00Z"),
            Instant.parse("2027-05-03T08:30:00Z"), PunchOrigin.WEB, Optional.empty(), Optional.empty(), Optional.empty());
    private final InMemoryPunchStore store = new InMemoryPunchStore();
    private final List<Punch> announced = new ArrayList<>();

    @BeforeEach
    void recordTheOriginal() {
        store.recordEntry(new OpenEntry(original, now, now));
    }

    @Test
    void recordsAnotherPunchAndKeepsTheOriginal() {
        Operation.Output output = correct("original", "2027-05-03T08:00:00Z", manager);

        assertThat(output).isEqualTo(Operation.Output.created("IN ana"));
        assertThat(store.punches()).containsExactly(original, new Punch("correction", "ana", original.workdayDate(),
                original.slotStart(), PunchType.IN, Instant.parse("2027-05-03T08:00:00Z"), now, PunchOrigin.MANUAL,
                Optional.of("account"), Optional.of("Se olvidó"), Optional.of("original")));
    }

    @Test
    void onlyAManagerCorrects() {
        assertThat(correct("original", "2027-05-03T08:00:00Z", Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "luis")))
                .isEqualTo(Operation.Output.forbidden(CorrectPunchOperation.managerReason));
    }

    @Test
    void nobodyCorrectsTheirOwnPunches() {
        assertThat(correct("original", "2027-05-03T08:00:00Z", Map.of("X-Role", "MANAGER", "X-Employee-Id", "ana")))
                .isEqualTo(Operation.Output.forbidden(CorrectPunchOperation.ownReason));
        assertThat(store.punches()).containsExactly(original);
    }

    @Test
    void theTimeAndTheReasonAreRequired() {
        assertThat(correct("original", "", manager))
                .isEqualTo(Operation.Output.badRequest(CorrectPunchOperation.missingReason));
    }

    @Test
    void thePunchMustExist() {
        assertThat(correct("other", "2027-05-03T08:00:00Z", manager))
                .isEqualTo(Operation.Output.notFound(CorrectPunchOperation.unknownReason));
    }

    @Test
    void theTimeCanBeNowButNotLater() {
        assertThat(correct("original", now.plusSeconds(1).toString(), manager))
                .isEqualTo(Operation.Output.badRequest(CorrectPunchOperation.futureReason));
        assertThat(correct("original", now.toString(), manager).status()).isEqualTo(201);
    }

    @Test
    void aPunchIsCorrectedOnlyOnce() {
        correct("original", "2027-05-03T08:00:00Z", manager);
        assertThat(correct("original", "2027-05-03T08:10:00Z", manager))
                .isEqualTo(Operation.Output.conflict(CorrectPunchOperation.alreadyCorrectedReason));
        assertThat(store.punches()).hasSize(2);
        assertThat(announced).containsExactly(store.punches().getLast());
    }

    private Operation.Output correct(String id, String body, Map<String, String> headers) {
        return new CorrectPunchOperation(CorrectPunchOperationTest::requestAt, store, () -> now, () -> "correction",
                new FakePunchSerializer(), new PunchEvents(List.of(announced::add))).execute(new FakeInput(body, Map.of("id", id), Map.of(), headers));
    }

    private static Optional<CorrectionRequest> requestAt(String body) {
        return Optional.of(body).filter(at -> !at.isEmpty())
                .map(at -> new CorrectionRequest(Instant.parse(at), "Se olvidó"));
    }
}
