package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.ports.HolidaySerializer;

import java.util.List;

public class FakeHolidaySerializer implements HolidaySerializer {

    @Override
    public String serialize(Holiday holiday) {
        return holiday.date().toString();
    }

    @Override
    public String serialize(List<Holiday> holidays) {
        return String.join(",", holidays.stream().map(this::serialize).toList());
    }
}
