package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.operations.RetrievePunchesOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RetrievePunchesOperationTest {
    private static final Map<String, String> manager = Map.of("X-Role", "MANAGER");
    private static final Map<String, String> ana = Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "ana");
    private static final Instant at = Instant.parse("2027-05-03T08:00:00Z");
    private final InMemoryPunchStore store = new InMemoryPunchStore();

    @BeforeEach
    void recordPunches() {
        Punch entry = punch("entry", PunchType.IN, Optional.empty());
        store.recordEntry(new OpenEntry(entry, at, at));
        store.recordExit(punch("exit", PunchType.OUT, Optional.empty()));
        store.recordCorrection(punch("correction", PunchType.OUT, Optional.of("exit")));
    }

    @Test
    void showsTheCorrectionInsteadOfTheOriginal() {
        assertThat(retrieve("ana", "2027-05-03", "2027-05-03", ana)).isEqualTo(Operation.Output.ok("entry,correction"));
        assertThat(retrieve("ana", "2027-05-04", "2027-05-05", manager)).isEqualTo(Operation.Output.ok(""));
    }

    @Test
    void anEmployeeSeesOnlyTheirOwn() {
        assertThat(retrieve("luis", "2027-05-03", "2027-05-03", ana))
                .isEqualTo(Operation.Output.forbidden(RetrievePunchesOperation.forbiddenReason));
    }

    @Test
    void theEmployeeAndTheDatesInOrderAreRequired() {
        assertThat(new RetrievePunchesOperation(store, new FakePunchSerializer()).execute(FakeInput.empty()))
                .isEqualTo(Operation.Output.badRequest(RetrievePunchesOperation.missingReason));
        assertThat(retrieve("ana", "2027-05-04", "2027-05-03", manager))
                .isEqualTo(Operation.Output.badRequest(RetrievePunchesOperation.datesReason));
        assertThat(retrieve("ana", "mayo", "2027-05-03", manager))
                .isEqualTo(Operation.Output.badRequest(RetrievePunchesOperation.datesReason));
    }

    @Test
    void oneYearAtMost() {
        assertThat(retrieve("ana", "2027-01-01", "2027-12-31", manager).status()).isEqualTo(200);
        assertThat(retrieve("ana", "2027-01-01", "2028-01-01", manager))
                .isEqualTo(Operation.Output.badRequest(RetrievePunchesOperation.tooLongReason));
    }

    private Operation.Output retrieve(String employeeId, String from, String to, Map<String, String> headers) {
        return new RetrievePunchesOperation(store, new FakePunchSerializer()).execute(new FakeInput("", Map.of(),
                Map.of("employeeId", employeeId, "from", from, "to", to), headers));
    }

    private static Punch punch(String id, PunchType type, Optional<String> replacesId) {
        return new Punch(id, "ana", LocalDate.of(2027, 5, 3), at, type, at, at, PunchOrigin.WEB,
                Optional.empty(), Optional.empty(), replacesId);
    }
}
