package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class RemoveGuardOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede borrar guardias";
    public static final String notFoundReason = "Esa guardia no existe";
    public static final String startedReason = "No se puede borrar una guardia que ya ha empezado";
    private final GuardStore guards;
    private final Clock clock;

    public RemoveGuardOperation(GuardStore guards, Clock clock) {
        this.guards = guards;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<SavedGuard> guard = guards.find(input.pathParam("id"));
        if (guard.isEmpty()) return Output.notFound(notFoundReason);
        if (guard.get().hasStartedAt(clock.now())) return Output.conflict(startedReason);
        guards.remove(guard.get().id());
        return Output.noContent();
    }
}
