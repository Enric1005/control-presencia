package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.model.schedule.ScheduleRequest;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleDeserializer;
import software.ulpgc.presence.architecture.ports.ScheduleRequestDeserializer;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.util.Optional;

public class CreateScheduleOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede crear horarios";
    public static final String missingReason = "Escribe el nombre y los datos del horario";
    public static final String nameReason = "Escribe un nombre de 100 caracteres como máximo";
    public static final String scheduleReason = "Revisa los días y las horas del horario";
    private final ScheduleRequestDeserializer requestDeserializer;
    private final ScheduleDeserializer scheduleDeserializer;
    private final ScheduleStore schedules;
    private final IdGenerator idGenerator;
    private final ScheduleSerializer serializer;

    public CreateScheduleOperation(ScheduleRequestDeserializer requestDeserializer, ScheduleDeserializer scheduleDeserializer,
                                   ScheduleStore schedules, IdGenerator idGenerator, ScheduleSerializer serializer) {
        this.requestDeserializer = requestDeserializer;
        this.scheduleDeserializer = scheduleDeserializer;
        this.schedules = schedules;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<ScheduleRequest> request = requestDeserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidName()) return Output.badRequest(nameReason);
        if (scheduleDeserializer.deserialize(request.get().data()).isEmpty()) return Output.badRequest(scheduleReason);
        return create(request.get());
    }

    private Output create(ScheduleRequest request) {
        SavedSchedule schedule = new SavedSchedule(idGenerator.generate(), request.name(), request.data());
        schedules.add(schedule);
        return Output.created(serializer.serialize(schedule));
    }
}
