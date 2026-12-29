package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.domain.PunchWindow;
import software.ulpgc.presence.architecture.model.ManualPunchRequest;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.WorkdaySlot;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.ManualPunchDeserializer;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchSerializer;
import software.ulpgc.presence.architecture.ports.PunchStore;
import software.ulpgc.presence.architecture.ports.WorkdayCalendar;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RecordManualPunchOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede apuntar fichajes de otra persona";
    public static final String missingReason = "Elige la persona, si es entrada o salida, la hora y el motivo";
    public static final String ownReason = "No puedes apuntar tus propios fichajes";
    public static final String futureReason = "La hora no puede ser posterior a ahora";
    public static final String alreadyInReason = "Esa persona ya tiene una entrada sin salida";
    public static final String noWorkdayReason = "Esa persona no tenía jornada ese día";
    public static final String outsideReason = "A esa hora no podía entrar. Se puede desde una hora antes del turno hasta que termina";
    public static final String notInReason = "Esa persona no tiene una entrada abierta. Si la salida ya está apuntada, corrígela";
    public static final String exitBeforeEntryReason = "La salida no puede ser anterior a la entrada";
    private final ManualPunchDeserializer deserializer;
    private final PunchStore store;
    private final WorkdayCalendar calendar;
    private final Clock clock;
    private final IdGenerator ids;
    private final PunchSerializer serializer;
    private final PunchEvents events;

    public RecordManualPunchOperation(ManualPunchDeserializer deserializer, PunchStore store, WorkdayCalendar calendar,
                                      Clock clock, IdGenerator ids, PunchSerializer serializer, PunchEvents events) {
        this.deserializer = deserializer;
        this.store = store;
        this.calendar = calendar;
        this.clock = clock;
        this.ids = ids;
        this.serializer = serializer;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Caller caller = Caller.of(input);
        if (!caller.isManager()) return Output.forbidden(managerReason);
        Optional<ManualPunchRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (caller.is(request.get().employeeId())) return Output.forbidden(ownReason);
        if (request.get().at().isAfter(clock.now())) return Output.badRequest(futureReason);
        return request.get().type() == PunchType.IN ? enter(request.get(), caller) : leave(request.get(), caller);
    }

    private Output enter(ManualPunchRequest request, Caller caller) {
        if (store.findOpenEntry(request.employeeId()).isPresent()) return Output.conflict(alreadyInReason);
        List<WorkdaySlot> slots = calendar.slotsAround(request.employeeId(), request.at());
        if (slots.isEmpty()) return Output.conflict(noWorkdayReason);
        Optional<WorkdaySlot> slot = new PunchWindow(slots).slotAt(request.at());
        if (slot.isEmpty()) return Output.conflict(outsideReason);
        return recordEntry(request, slot.get(), caller);
    }

    private Output recordEntry(ManualPunchRequest request, WorkdaySlot slot, Caller caller) {
        Punch entry = punchOf(request, slot.workdayDate(), slot.startsAt(), caller);
        boolean recorded = store.recordEntry(new OpenEntry(entry, slot.exitAt(), slot.closeAt()));
        if (!recorded) return Output.conflict(alreadyInReason);
        events.publish(entry);
        return Output.created(serializer.serialize(entry));
    }

    private Output leave(ManualPunchRequest request, Caller caller) {
        Optional<OpenEntry> open = store.findOpenEntry(request.employeeId());
        if (open.isEmpty()) return Output.conflict(notInReason);
        Punch entry = open.get().punch();
        if (request.at().isBefore(entry.at())) return Output.badRequest(exitBeforeEntryReason);
        Punch exit = punchOf(request, entry.workdayDate(), entry.slotStart(), caller);
        if (!store.recordExit(exit)) return Output.conflict(notInReason);
        events.publish(exit);
        return Output.created(serializer.serialize(exit));
    }

    private Punch punchOf(ManualPunchRequest request, LocalDate workdayDate, Instant slotStart, Caller caller) {
        return new Punch(ids.generate(), request.employeeId(), workdayDate, slotStart, request.type(), request.at(),
                clock.now(), PunchOrigin.MANUAL, caller.accountId(), Optional.of(request.reason()), Optional.empty());
    }
}
