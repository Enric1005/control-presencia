package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.util.Optional;

public class RetrieveScheduleOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver los horarios";
    public static final String notFoundReason = "Ese horario no existe";
    private final ScheduleStore schedules;
    private final ScheduleSerializer serializer;

    public RetrieveScheduleOperation(ScheduleStore schedules, ScheduleSerializer serializer) {
        this.schedules = schedules;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<SavedSchedule> schedule = schedules.find(input.pathParam("id"));
        if (schedule.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(schedule.get()));
    }
}
