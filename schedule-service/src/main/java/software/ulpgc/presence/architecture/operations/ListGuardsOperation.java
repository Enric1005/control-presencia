package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.GuardSerializer;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.List;
import java.util.Optional;

public class ListGuardsOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver las guardias";
    private final GuardStore guards;
    private final GuardSerializer serializer;

    public ListGuardsOperation(GuardStore guards, GuardSerializer serializer) {
        this.guards = guards;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return Output.ok(serializer.serialize(guardsOf(input.queryParam("employeeId"))));
    }

    private List<SavedGuard> guardsOf(Optional<String> employeeId) {
        if (employeeId.isEmpty()) return guards.findAll();
        return guards.findOf(employeeId.get());
    }
}
