package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.ExceptionSerializer;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.List;
import java.util.Optional;

public class ListExceptionsOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver los cambios de horario";
    private final ExceptionStore exceptions;
    private final ExceptionSerializer serializer;

    public ListExceptionsOperation(ExceptionStore exceptions, ExceptionSerializer serializer) {
        this.exceptions = exceptions;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return Output.ok(serializer.serialize(exceptionsOf(input.queryParam("employeeId"))));
    }

    private List<SavedException> exceptionsOf(Optional<String> employeeId) {
        if (employeeId.isEmpty()) return exceptions.findAll();
        return exceptions.findOf(employeeId.get());
    }
}
