package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.Operation;

public class ManagerOnlyOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver los equipos";
    private final Operation operation;

    public ManagerOnlyOperation(Operation operation) {
        this.operation = operation;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return operation.execute(input);
    }
}
