package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.JustificationDeserializer;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class JustifyIncidentOperation implements Operation {
    public static final String missingReason = "Escribe el motivo, con 500 caracteres como máximo";
    public static final String unknownReason = "Esa incidencia no existe";
    public static final String othersReason = "Solo puedes justificar tus propias incidencias";
    public static final String statusReason = "Esta incidencia ya no se puede justificar";
    public static final String changedReason = "La incidencia ha cambiado mientras escribías. Vuelve a abrirla";
    private final JustificationDeserializer deserializer;
    private final IncidentStore store;
    private final Clock clock;
    private final IncidentSerializer serializer;
    private final IncidentEvents events;

    public JustifyIncidentOperation(JustificationDeserializer deserializer, IncidentStore store, Clock clock,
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
        Optional<String> text = deserializer.deserialize(input.body());
        if (text.isEmpty()) return Output.badRequest(missingReason);
        Optional<Incident> incident = store.find(input.pathParam("id"));
        if (incident.isEmpty()) return Output.notFound(unknownReason);
        if (!caller.is(incident.get().employeeId())) return Output.forbidden(othersReason);
        if (!incident.get().canBecome(IncidentStatus.PENDING_REVIEW)) return Output.conflict(statusReason);
        return save(incident.get().with(justification(text.get(), caller)));
    }

    private IncidentChange justification(String text, Caller caller) {
        return new IncidentChange(IncidentStatus.PENDING_REVIEW, caller.accountId(), Optional.of(text), clock.now());
    }

    private Output save(Incident justified) {
        if (!store.update(justified)) return Output.conflict(changedReason);
        events.publish(justified);
        return Output.ok(serializer.serialize(justified));
    }
}
