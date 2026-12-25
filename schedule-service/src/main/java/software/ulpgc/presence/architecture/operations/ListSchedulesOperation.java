package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

public class ListSchedulesOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver los horarios";
    private final ScheduleStore schedules;
    private final ScheduleSerializer serializer;

    public ListSchedulesOperation(ScheduleStore schedules, ScheduleSerializer serializer) {
        this.schedules = schedules;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return Output.ok(serializer.serialize(schedules.findAll()));
    }
}
