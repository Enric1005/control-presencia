package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.ReviewRequest;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ReviewDeserializer;

import java.util.Optional;

public class ReviewIncidentOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede revisar incidencias";
    public static final String missingReason = "Elige si la aceptas o la rechazas. El comentario, con 500 caracteres como máximo";
    public static final String unknownReason = "Esa incidencia no existe";
    public static final String ownReason = "No puedes revisar tus propias incidencias";
    public static final String statusReason = "Solo se puede revisar una incidencia justificada que nadie haya revisado";
    public static final String changedReason = "La incidencia ha cambiado mientras la revisabas. Vuelve a abrirla";
    private final ReviewDeserializer deserializer;
    private final IncidentStore store;
    private final Clock clock;
    private final IncidentSerializer serializer;
    private final IncidentEvents events;

    public ReviewIncidentOperation(ReviewDeserializer deserializer, IncidentStore store, Clock clock,
                                  IncidentSerializer serializer, IncidentEvents events) {
        this.deserializer = deserializer;
        this.store = store;
        this.clock = clock;
        this.serializer = serializer;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Caller caller = Caller.of(input);
        if (!caller.isManager()) return Output.forbidden(managerReason);
        Optional<ReviewRequest> review = deserializer.deserialize(input.body());
        if (review.isEmpty()) return Output.badRequest(missingReason);
        Optional<Incident> incident = store.find(input.pathParam("id"));
        if (incident.isEmpty()) return Output.notFound(unknownReason);
        if (caller.is(incident.get().employeeId())) return Output.forbidden(ownReason);
        if (!incident.get().canBecome(review.get().decision())) return Output.conflict(statusReason);
        return save(incident.get().with(changeOf(review.get(), caller)));
    }

    private IncidentChange changeOf(ReviewRequest review, Caller caller) {
        return new IncidentChange(review.decision(), caller.accountId(), review.comment(), clock.now());
    }

    private Output save(Incident reviewed) {
        if (!store.update(reviewed)) return Output.conflict(changedReason);
        events.publish(reviewed);
        return Output.ok(serializer.serialize(reviewed));
    }
}
