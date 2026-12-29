package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.domain.PunchWindow;
import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.WorkdaySlot;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchSerializer;
import software.ulpgc.presence.architecture.ports.PunchStore;
import software.ulpgc.presence.architecture.ports.PunchTypeDeserializer;
import software.ulpgc.presence.architecture.ports.WorkdayCalendar;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RecordPunchOperation implements Operation {
    public static final String employeeReason = "Tu cuenta no es de un empleado, así que no puede fichar";
    public static final String typeReason = "Elige si fichas la entrada o la salida";
    public static final String alreadyInReason = "Ya has fichado la entrada";
    public static final String noWorkdayReason = "Hoy no tienes jornada";
    public static final String outsideReason = "Puedes fichar la entrada desde una hora antes de tu turno hasta que termina";
    public static final String notInReason = "Primero tienes que fichar la entrada";
    private final PunchTypeDeserializer deserializer;
    private final PunchStore store;
    private final WorkdayCalendar calendar;
    private final Clock clock;
    private final IdGenerator ids;
    private final PunchSerializer serializer;
    private final PunchEvents events;

    public RecordPunchOperation(PunchTypeDeserializer deserializer, PunchStore store, WorkdayCalendar calendar,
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
        Optional<String> employeeId = Caller.of(input).employeeId();
        if (employeeId.isEmpty()) return Output.forbidden(employeeReason);
        Optional<PunchType> type = deserializer.deserialize(input.body());
        if (type.isEmpty()) return Output.badRequest(typeReason);
        Instant now = clock.now();
        return type.get() == PunchType.IN ? enter(employeeId.get(), now) : leave(employeeId.get(), now);
    }

    private Output enter(String employeeId, Instant now) {
        if (store.findOpenEntry(employeeId).isPresent()) return Output.conflict(alreadyInReason);
        List<WorkdaySlot> slots = calendar.slotsAround(employeeId, now);
        if (slots.isEmpty()) return Output.conflict(noWorkdayReason);
        Optional<WorkdaySlot> slot = new PunchWindow(slots).slotAt(now);
        if (slot.isEmpty()) return Output.conflict(outsideReason);
        return recordEntry(employeeId, slot.get(), now);
    }

    private Output recordEntry(String employeeId, WorkdaySlot slot, Instant now) {
        Punch entry = punchOf(PunchType.IN, employeeId, slot.workdayDate(), slot.startsAt(), now);
        boolean recorded = store.recordEntry(new OpenEntry(entry, slot.exitAt(), slot.closeAt()));
        if (!recorded) return Output.conflict(alreadyInReason);
        events.publish(entry);
        return Output.created(serializer.serialize(entry));
    }

    private Output leave(String employeeId, Instant now) {
        Optional<OpenEntry> open = store.findOpenEntry(employeeId);
        if (open.isEmpty()) return Output.conflict(notInReason);
        Punch entry = open.get().punch();
        Punch exit = punchOf(PunchType.OUT, employeeId, entry.workdayDate(), entry.slotStart(), now);
        if (!store.recordExit(exit)) return Output.conflict(notInReason);
        events.publish(exit);
        return Output.created(serializer.serialize(exit));
    }

    private Punch punchOf(PunchType type, String employeeId, LocalDate workdayDate, Instant slotStart, Instant now) {
        return new Punch(ids.generate(), employeeId, workdayDate, slotStart, type, now, now, PunchOrigin.WEB,
                Optional.empty(), Optional.empty(), Optional.empty());
    }
}
