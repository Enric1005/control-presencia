package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.RetrieveWorkdaysOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveWorkdaysOperationTest {
    private static final Map<String, String> ana = Map.of("X-Employee-Id", "ana", "X-Role", "EMPLOYEE");
    private static final Map<String, String> manager = Map.of("X-Role", "MANAGER");
    private static final LocalDate monday = WorkdayScenario.monday;
    private final WorkdayScenario scenario = new WorkdayScenario();

    @Test
    void anEmployeeSeesTheirOwnDaysWithoutWorkOnTheHoliday() {
        assertThat(retrieve("ana", monday, monday.plusDays(2), ana))
                .isEqualTo(Operation.Output.ok("ana 2027-03-01 1,ana 2027-03-02 0,ana 2027-03-03 1"));
    }

    @Test
    void aManagerSeesThoseOfAnyone() {
        assertThat(retrieve("luis", monday, monday.plusDays(2), manager))
                .isEqualTo(Operation.Output.ok("luis 2027-03-01 1,luis 2027-03-02 0,luis 2027-03-03 0"));
        assertThat(retrieve("missing", monday, monday, manager)).isEqualTo(Operation.Output.notFound(RetrieveWorkdaysOperation.notFoundReason));
    }

    @Test
    void anEmployeeCannotSeeThoseOfOthers() {
        assertThat(retrieve("luis", monday, monday, ana)).isEqualTo(Operation.Output.forbidden(RetrieveWorkdaysOperation.forbiddenReason));
    }

    @Test
    void asksForTheEmployeeAndForDatesInOrder() {
        assertThat(retrieve(Map.of(), manager)).isEqualTo(Operation.Output.badRequest(RetrieveWorkdaysOperation.missingReason));
        assertThat(retrieve(Map.of("employeeId", "ana", "from", "2027-03-01"), manager))
                .isEqualTo(Operation.Output.badRequest(RetrieveWorkdaysOperation.datesReason));
        assertThat(retrieve("ana", monday, monday.minusDays(1), manager))
                .isEqualTo(Operation.Output.badRequest(RetrieveWorkdaysOperation.datesReason));
    }

    @Test
    void coversAYearAtMost() {
        assertThat(retrieve("ana", monday, monday.plusYears(1).minusDays(1), manager).isSuccessful()).isTrue();
        assertThat(retrieve("ana", monday, monday.plusYears(1), manager))
                .isEqualTo(Operation.Output.badRequest(RetrieveWorkdaysOperation.tooLongReason));
    }

    private Operation.Output retrieve(String employeeId, LocalDate from, LocalDate to, Map<String, String> headers) {
        return retrieve(Map.of("employeeId", employeeId, "from", from.toString(), "to", to.toString()), headers);
    }

    private Operation.Output retrieve(Map<String, String> queryParams, Map<String, String> headers) {
        return new RetrieveWorkdaysOperation(scenario.employees(), scenario.reader(), new FakeWorkdaySerializer())
                .execute(new FakeInput("", Map.of(), queryParams, headers));
    }
}
