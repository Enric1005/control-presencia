package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ListSchedulesOperationTest {
    private final ScheduleStore schedules = new InMemoryScheduleStore();

    @Test
    void aManagerSeesAll() {
        schedules.add(new SavedSchedule("schedule-1", "Oficina", "{}"));
        schedules.add(new SavedSchedule("schedule-2", "Hospital", "{}"));

        assertThat(listAs("MANAGER")).isEqualTo(Operation.Output.ok("schedule-1,schedule-2"));
    }

    @Test
    void anEmployeeCannotSeeThem() {
        assertThat(listAs("EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ListSchedulesOperation.managerReason));
    }

    private Operation.Output listAs(String role) {
        return new ListSchedulesOperation(schedules, new FakeScheduleSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
