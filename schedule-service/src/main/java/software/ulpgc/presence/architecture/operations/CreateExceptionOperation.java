package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.exception.ExceptionRequest;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.ExceptionRequestDeserializer;
import software.ulpgc.presence.architecture.ports.ExceptionSerializer;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class CreateExceptionOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede cambiar el horario de unos días";
    public static final String missingReason = "Elige el empleado, los días y el motivo, y revisa las horas";
    public static final String reasonReason = "Escribe un motivo de 200 caracteres como máximo";
    public static final String slotsReason = "Las horas tienen que ir en orden y sin pisarse";
    public static final String employeeReason = "Ese empleado no existe";
    public static final String overlapReason = "Ya tiene un cambio de horario en esos días";
    private final ExceptionRequestDeserializer deserializer;
    private final EmployeeDirectory employees;
    private final ExceptionStore exceptions;
    private final IdGenerator idGenerator;
    private final ExceptionSerializer serializer;

    public CreateExceptionOperation(ExceptionRequestDeserializer deserializer, EmployeeDirectory employees, ExceptionStore exceptions,
                                    IdGenerator idGenerator, ExceptionSerializer serializer) {
        this.deserializer = deserializer;
        this.employees = employees;
        this.exceptions = exceptions;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<ExceptionRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidReason()) return Output.badRequest(reasonReason);
        if (!request.get().hasValidDates()) return Output.badRequest(ScheduleException.endBeforeStartReason);
        if (!request.get().hasValidSlots()) return Output.badRequest(slotsReason);
        if (employees.find(request.get().employeeId()).isEmpty()) return Output.notFound(employeeReason);
        return create(request.get().toException());
    }

    private Output create(ScheduleException exception) {
        if (overlapsAnother(exception)) return Output.conflict(overlapReason);
        SavedException saved = new SavedException(idGenerator.generate(), exception);
        exceptions.add(saved);
        return Output.created(serializer.serialize(saved));
    }

    private boolean overlapsAnother(ScheduleException exception) {
        return exceptions.findOf(exception.employeeId()).stream().anyMatch(other -> other.exception().overlaps(exception));
    }
}
