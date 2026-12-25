package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.GuardRequest;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.GuardRequestDeserializer;
import software.ulpgc.presence.architecture.ports.GuardSerializer;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class CreateGuardOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede crear guardias";
    public static final String missingReason = "Elige el empleado y cuándo empieza y acaba la guardia";
    public static final String employeeReason = "Ese empleado no existe";
    public static final String overlapReason = "Ya tiene una guardia en esas horas";
    private final GuardRequestDeserializer deserializer;
    private final EmployeeDirectory employees;
    private final GuardStore guards;
    private final IdGenerator idGenerator;
    private final GuardSerializer serializer;

    public CreateGuardOperation(GuardRequestDeserializer deserializer, EmployeeDirectory employees, GuardStore guards,
                                IdGenerator idGenerator, GuardSerializer serializer) {
        this.deserializer = deserializer;
        this.employees = employees;
        this.guards = guards;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<GuardRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().endsAfterStarting()) return Output.badRequest(Guard.endBeforeStartReason);
        if (request.get().isTooLong()) return Output.badRequest(Guard.tooLongReason);
        if (employees.find(request.get().employeeId()).isEmpty()) return Output.notFound(employeeReason);
        return create(request.get().toGuard());
    }

    private Output create(Guard guard) {
        if (overlapsAnother(guard)) return Output.conflict(overlapReason);
        SavedGuard saved = new SavedGuard(idGenerator.generate(), guard);
        guards.add(saved);
        return Output.created(serializer.serialize(saved));
    }

    private boolean overlapsAnother(Guard guard) {
        return guards.findOf(guard.employeeId()).stream().anyMatch(other -> other.guard().overlaps(guard));
    }
}
