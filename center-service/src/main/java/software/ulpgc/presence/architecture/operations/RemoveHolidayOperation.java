package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.Optional;

public class RemoveHolidayOperation implements Operation {
    public static final String dateReason = "La fecha no es válida";
    private final CenterStore centers;
    private final HolidayStore holidays;
    private final Clock clock;

    public RemoveHolidayOperation(CenterStore centers, HolidayStore holidays, Clock clock) {
        this.centers = centers;
        this.holidays = holidays;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(AddHolidayOperation.managerReason);
        Optional<Center> center = centers.find(input.pathParam("id"));
        if (center.isEmpty()) return Output.notFound(AddHolidayOperation.notFoundReason);
        Optional<LocalDate> date = RequestedDate.in(input.pathParam("date"));
        if (date.isEmpty()) return Output.badRequest(dateReason);
        if (center.get().isPast(date.get(), clock.now())) return Output.badRequest(AddHolidayOperation.pastReason);
        holidays.remove(center.get().id(), date.get());
        return Output.noContent();
    }
}
