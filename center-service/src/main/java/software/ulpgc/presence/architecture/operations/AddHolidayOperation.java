package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.HolidayDeserializer;
import software.ulpgc.presence.architecture.ports.HolidaySerializer;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class AddHolidayOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede cambiar los festivos";
    public static final String notFoundReason = "El centro no existe";
    public static final String missingReason = "Revisa la fecha y el nombre del festivo";
    public static final String nameReason = "Escribe un nombre de 100 caracteres como máximo";
    public static final String pastReason = "Solo puedes cambiar festivos de hoy en adelante";
    public static final String repeatedReason = "Ese día ya es festivo";
    private final HolidayDeserializer deserializer;
    private final CenterStore centers;
    private final HolidayStore holidays;
    private final Clock clock;
    private final HolidaySerializer serializer;

    public AddHolidayOperation(HolidayDeserializer deserializer, CenterStore centers, HolidayStore holidays, Clock clock,
                               HolidaySerializer serializer) {
        this.deserializer = deserializer;
        this.centers = centers;
        this.holidays = holidays;
        this.clock = clock;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<Center> center = centers.find(input.pathParam("id"));
        if (center.isEmpty()) return Output.notFound(notFoundReason);
        Optional<Holiday> holiday = deserializer.deserialize(input.body());
        if (holiday.isEmpty()) return Output.badRequest(missingReason);
        if (!holiday.get().hasValidName()) return Output.badRequest(nameReason);
        if (center.get().isPast(holiday.get().date(), clock.now())) return Output.badRequest(pastReason);
        return add(center.get(), holiday.get());
    }

    private Output add(Center center, Holiday holiday) {
        if (!holidays.add(center.id(), holiday)) return Output.conflict(repeatedReason);
        return Output.created(serializer.serialize(holiday));
    }
}
