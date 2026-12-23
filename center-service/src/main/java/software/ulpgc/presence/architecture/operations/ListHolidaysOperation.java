package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.HolidaySerializer;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class ListHolidaysOperation implements Operation {
    public static final String yearReason = "Escribe un año de cuatro cifras";
    private final CenterStore centers;
    private final HolidayStore holidays;
    private final HolidaySerializer serializer;

    public ListHolidaysOperation(CenterStore centers, HolidayStore holidays, HolidaySerializer serializer) {
        this.centers = centers;
        this.holidays = holidays;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        String centerId = input.pathParam("id");
        if (centers.find(centerId).isEmpty()) return Output.notFound(AddHolidayOperation.notFoundReason);
        Optional<Integer> year = input.queryParam("year").filter(text -> text.matches("[0-9]{4}")).map(Integer::valueOf);
        if (year.isEmpty()) return Output.badRequest(yearReason);
        return Output.ok(serializer.serialize(holidays.findByYear(centerId, year.get())));
    }
}
