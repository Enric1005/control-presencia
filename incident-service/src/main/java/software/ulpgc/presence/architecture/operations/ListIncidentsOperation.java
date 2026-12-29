package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.RequestedFilter;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class ListIncidentsOperation implements Operation {
    public static final String filterReason = "Revisa los filtros: alguno no está bien escrito";
    public static final String forbiddenReason = "Solo puedes ver tus propias incidencias";
    private final IncidentStore store;
    private final IncidentSerializer serializer;

    public ListIncidentsOperation(IncidentStore store, IncidentSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<IncidentFilter> filter = RequestedFilter.in(input);
        if (filter.isEmpty()) return Output.badRequest(filterReason);
        if (!canSee(filter.get(), Caller.of(input))) return Output.forbidden(forbiddenReason);
        return Output.ok(serializer.serialize(store.findAll(filter.get())));
    }

    private boolean canSee(IncidentFilter filter, Caller caller) {
        return caller.isManager() || filter.employeeId().filter(caller::is).isPresent();
    }
}
