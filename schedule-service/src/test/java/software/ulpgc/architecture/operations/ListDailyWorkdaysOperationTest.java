package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.ListDailyWorkdaysOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ListDailyWorkdaysOperationTest {
    private final WorkdayScenario scenario = new WorkdayScenario();

    @Test
    void showsEveryoneWhoWorksThatDayAndTheActiveOnesWhoDoNot() {
        assertThat(list(Map.of("date", "2027-03-01")))
                .isEqualTo(Operation.Output.ok("ana 2027-03-01 1,luis 2027-03-01 1,eva 2027-03-01 0,former 2027-03-01 1"));
    }

    @Test
    void aFormerEmployeeDisappearsAfterTheLastDay() {
        assertThat(list(Map.of("date", "2027-03-03")))
                .isEqualTo(Operation.Output.ok("ana 2027-03-03 1,luis 2027-03-03 0,eva 2027-03-03 1"));
    }

    @Test
    void needsAValidDate() {
        assertThat(list(Map.of())).isEqualTo(Operation.Output.badRequest(ListDailyWorkdaysOperation.dateReason));
        assertThat(list(Map.of("date", "hoy"))).isEqualTo(Operation.Output.badRequest(ListDailyWorkdaysOperation.dateReason));
    }

    private Operation.Output list(Map<String, String> queryParams) {
        return new ListDailyWorkdaysOperation(scenario.employees(), scenario.reader(), new FakeWorkdaySerializer())
                .execute(new FakeInput("", Map.of(), queryParams, Map.of()));
    }
}
