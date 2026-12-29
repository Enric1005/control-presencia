package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.CorrectionRequest;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.CorrectionDeserializer;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchSerializer;
import software.ulpgc.presence.architecture.ports.PunchStore;

import java.time.Instant;
import java.util.Optional;

public class CorrectPunchOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede corregir fichajes";
    public static final String missingReason = "Escribe la hora correcta y el motivo";
    public static final String unknownReason = "Ese fichaje no existe";
    public static final String ownReason = "No puedes corregir tus propios fichajes";
    public static final String futureReason = "La hora no puede ser posterior a ahora";
    public static final String alreadyCorrectedReason = "Ese fichaje ya se ha corregido. Corrige el último";
    private final CorrectionDeserializer deserializer;
    private final PunchStore store;
    private final Clock clock;
    private final IdGenerator ids;
    private final PunchSerializer serializer;
    private final PunchEvents events;

    public CorrectPunchOperation(CorrectionDeserializer deserializer, PunchStore store, Clock clock, IdGenerator ids,
                                 PunchSerializer serializer, PunchEvents events) {
        this.deserializer = deserializer;
        this.store = store;
        this.clock = clock;
        this.ids = ids;
        this.serializer = serializer;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Caller caller = Caller.of(input);
        if (!caller.isManager()) return Output.forbidden(managerReason);
        Optional<CorrectionRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        Optional<Punch> original = store.find(input.pathParam("id"));
        if (original.isEmpty()) return Output.notFound(unknownReason);
        if (caller.is(original.get().employeeId())) return Output.forbidden(ownReason);
        return correct(original.get(), request.get(), caller);
    }

    private Output correct(Punch original, CorrectionRequest request, Caller caller) {
        Instant now = clock.now();
        if (request.at().isAfter(now)) return Output.badRequest(futureReason);
        Punch correction = correctionOf(original, request, caller, now);
        if (!store.recordCorrection(correction)) return Output.conflict(alreadyCorrectedReason);
        events.publish(correction);
        return Output.created(serializer.serialize(correction));
    }

    private Punch correctionOf(Punch original, CorrectionRequest request, Caller caller, Instant now) {
        return new Punch(ids.generate(), original.employeeId(), original.workdayDate(), original.slotStart(),
                original.type(), request.at(), now, PunchOrigin.MANUAL, caller.accountId(),
                Optional.of(request.reason()), Optional.of(original.id()));
    }
}
