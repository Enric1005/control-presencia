package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.operations.RetrieveScheduleOperation;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveScheduleOperationTest {
    private final ScheduleStore schedules = new InMemoryScheduleStore();

    @BeforeEach
    void addSchedule() {
        schedules.add(new SavedSchedule("schedule-1", "Oficina", "{}"));
    }

    @Test
    void aManagerSeesASchedule() {
        assertThat(retrieve("schedule-1", "MANAGER")).isEqualTo(Operation.Output.ok("schedule-1"));
    }

    @Test
    void rejectsAnEmployeeOrAnUnknownSchedule() {
        assertThat(retrieve("schedule-1", "EMPLOYEE")).isEqualTo(Operation.Output.forbidden(RetrieveScheduleOperation.managerReason));
        assertThat(retrieve("missing", "MANAGER")).isEqualTo(Operation.Output.notFound(RetrieveScheduleOperation.notFoundReason));
    }

    private Operation.Output retrieve(String id, String role) {
        return new RetrieveScheduleOperation(schedules, new FakeScheduleSerializer())
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of("X-Role", role)));
    }
}
