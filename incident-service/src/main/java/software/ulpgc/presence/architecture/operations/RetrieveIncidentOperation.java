package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class RetrieveIncidentOperation implements Operation {
    public static final String unknownReason = "Esa incidencia no existe";
    public static final String forbiddenReason = "Solo puedes ver tus propias incidencias";
    private final IncidentStore store;
    private final IncidentSerializer serializer;

    public RetrieveIncidentOperation(IncidentStore store, IncidentSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Incident> incident = store.find(input.pathParam("id"));
        if (incident.isEmpty()) return Output.notFound(unknownReason);
        if (!Caller.of(input).canSee(incident.get().employeeId())) return Output.forbidden(forbiddenReason);
        return Output.ok(serializer.serialize(incident.get()));
    }
}
