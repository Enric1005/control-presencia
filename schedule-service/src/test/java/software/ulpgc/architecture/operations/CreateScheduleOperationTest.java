package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.ScheduleRequest;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.operations.CreateScheduleOperation;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreateScheduleOperationTest {
    private static final String validData = "valid";
    private static final ScheduleRequest office = new ScheduleRequest("Oficina", validData);
    private static final Schedule schedule = new ContinuousSchedule(
            Set.of(DayOfWeek.MONDAY), new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), false);
    private final ScheduleStore schedules = new InMemoryScheduleStore();

    @Test
    void aManagerCreatesASchedule() {
        assertThat(create(Optional.of(office), "MANAGER")).isEqualTo(Operation.Output.created("schedule-1"));
        assertThat(schedules.findAll()).containsExactly(new SavedSchedule("schedule-1", "Oficina", validData));
    }

    @Test
    void anEmployeeCannotCreateSchedules() {
        assertRejected(create(Optional.of(office), "EMPLOYEE"), Operation.Output.forbidden(CreateScheduleOperation.managerReason));
    }

    @Test
    void rejectsMissingDataAndAnInvalidNameOrSchedule() {
        assertRejected(create(Optional.empty(), "MANAGER"), Operation.Output.badRequest(CreateScheduleOperation.missingReason));
        assertRejected(create(Optional.of(new ScheduleRequest(" ", validData)), "MANAGER"),
                Operation.Output.badRequest(CreateScheduleOperation.nameReason));
        assertRejected(create(Optional.of(new ScheduleRequest("Oficina", "wrong")), "MANAGER"),
                Operation.Output.badRequest(CreateScheduleOperation.scheduleReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(schedules.findAll()).isEmpty();
    }

    private Operation.Output create(Optional<ScheduleRequest> request, String role) {
        return new CreateScheduleOperation(body -> request, data -> Optional.of(schedule).filter(valid -> data.equals(validData)),
                schedules, () -> "schedule-1", new FakeScheduleSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
