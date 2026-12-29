package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.domain.EffectivePunches;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchSerializer;
import software.ulpgc.presence.architecture.ports.PunchStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RetrievePunchesOperation implements Operation {
    public static final String missingReason = "Elige un empleado";
    public static final String forbiddenReason = "Solo puedes ver tus propios fichajes";
    public static final String datesReason = "Escribe la primera y la última fecha, en ese orden";
    public static final String tooLongReason = "Elige un año como máximo";
    private final PunchStore store;
    private final PunchSerializer serializer;

    public RetrievePunchesOperation(PunchStore store, PunchSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> employeeId = input.queryParam("employeeId");
        if (employeeId.isEmpty()) return Output.badRequest(missingReason);
        if (!Caller.of(input).canSee(employeeId.get())) return Output.forbidden(forbiddenReason);
        Optional<LocalDate> from = input.queryParam("from").flatMap(RequestedDate::in);
        Optional<LocalDate> to = input.queryParam("to").flatMap(RequestedDate::in);
        if (from.isEmpty() || to.isEmpty() || to.get().isBefore(from.get())) return Output.badRequest(datesReason);
        if (!to.get().isBefore(from.get().plusYears(1))) return Output.badRequest(tooLongReason);
        return Output.ok(serializer.serialize(punchesOf(employeeId.get(), from.get(), to.get())));
    }

    private List<Punch> punchesOf(String employeeId, LocalDate from, LocalDate to) {
        return new EffectivePunches(store.findBetween(employeeId, from, to)).list();
    }
}
